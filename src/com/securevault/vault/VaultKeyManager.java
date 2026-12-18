
package com.securevault.vault;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import com.securevault.database.DatabaseConnection;
import com.securevault.security.EncryptionUtil;
import com.securevault.security.PasswordUtil;

public class VaultKeyManager {

    private static final int ITERATIONS = 210000;
    private static final int KEY_LENGTH = 256;

    public boolean hasVault(int userId) {

        String sql = "SELECT 1 FROM vault_keys WHERE user_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private String deriveKey(String password, String salt)
            throws Exception {

        byte[] saltBytes = Base64.getDecoder().decode(salt);

        PBEKeySpec spec = new PBEKeySpec(
            password.toCharArray(),
            saltBytes,
            ITERATIONS,
            KEY_LENGTH
        );

        try {
            SecretKeyFactory factory =
                SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            SecretKey key = factory.generateSecret(spec);

            return Base64.getEncoder()
                .encodeToString(key.getEncoded());

        } finally {
            spec.clearPassword();
        }
    }

    private String generateSalt() {

        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);

        return Base64.getEncoder().encodeToString(salt);
    }

    public boolean initializeVault(int userId, String password) {

        if (hasVault(userId)) {
            return false;
        }

        try {
            String masterKey = EncryptionUtil.generateKey();

            String salt = generateSalt();
            String wrappingKey = deriveKey(password, salt);

            String encryptedMasterKey =
                EncryptionUtil.encrypt(masterKey, wrappingKey);

            String sql = """
                INSERT INTO vault_keys
                (user_id, key_salt, encrypted_master_key)
                VALUES (?, ?, ?)
                """;

            try (Connection con = DatabaseConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, userId);
                ps.setString(2, salt);
                ps.setString(3, encryptedMasterKey);

                return ps.executeUpdate() == 1;
            }

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public String unlockVault(int userId, String password) {

        String sql = """
            SELECT key_salt, encrypted_master_key
            FROM vault_keys
            WHERE user_id = ?
            """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    return null;
                }

                String salt = rs.getString("key_salt");
                String encryptedMasterKey =
                    rs.getString("encrypted_master_key");

                String wrappingKey = deriveKey(password, salt);

                return EncryptionUtil.decrypt(
                    encryptedMasterKey, wrappingKey
                );
            }

        } catch (Exception e) {
            return null;
        }
    }

    public boolean changeVaultPassword(int userId,
                                       String oldPassword,
                                       String newPassword) {

        String masterKey = unlockVault(userId, oldPassword);

        if (masterKey == null) {
            return false;
        }

        try {
            String newSalt = generateSalt();
            String newWrappingKey = deriveKey(newPassword, newSalt);

            String encryptedMasterKey =
                EncryptionUtil.encrypt(masterKey, newWrappingKey);

            String sql = """
                UPDATE vault_keys
                SET key_salt = ?, encrypted_master_key = ?
                WHERE user_id = ?
                """;

            try (Connection con = DatabaseConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, newSalt);
                ps.setString(2, encryptedMasterKey);
                ps.setInt(3, userId);

                return ps.executeUpdate() == 1;
            }

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Updates vault key and login password in one transaction.
    public boolean changeAllPasswords(int userId,
                                      String oldPassword,
                                      String newPassword) {

        String masterKey = unlockVault(userId, oldPassword);

        if (masterKey == null) {
            return false;
        }

        try {
            String newKeySalt = generateSalt();
            String newWrappingKey =
                deriveKey(newPassword, newKeySalt);

            String encryptedMasterKey =
                EncryptionUtil.encrypt(masterKey, newWrappingKey);

            String newLoginSalt = PasswordUtil.generateSalt();

            String newLoginHash =
                PasswordUtil.hashPassword(newPassword, newLoginSalt);

            try (Connection con = DatabaseConnection.getConnection()) {

                con.setAutoCommit(false);

                try {
                    String vaultSQL = """
                        UPDATE vault_keys
                        SET key_salt = ?, encrypted_master_key = ?
                        WHERE user_id = ?
                        """;

                    try (PreparedStatement ps =
                             con.prepareStatement(vaultSQL)) {

                        ps.setString(1, newKeySalt);
                        ps.setString(2, encryptedMasterKey);
                        ps.setInt(3, userId);

                        if (ps.executeUpdate() != 1) {
                            con.rollback();
                            return false;
                        }
                    }

                    String userSQL = """
                        UPDATE users
                        SET password_hash = ?, salt = ?
                        WHERE user_id = ?
                        """;

                    try (PreparedStatement ps =
                             con.prepareStatement(userSQL)) {

                        ps.setString(1, newLoginHash);
                        ps.setString(2, newLoginSalt);
                        ps.setInt(3, userId);

                        if (ps.executeUpdate() != 1) {
                            con.rollback();
                            return false;
                        }
                    }

                    con.commit();
                    return true;

                } catch (Exception e) {
                    con.rollback();
                    throw e;

                } finally {
                    con.setAutoCommit(true);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
