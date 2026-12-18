
package com.securevault.security;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import java.security.SecureRandom;
import java.util.Base64;

public class EncryptionUtil {

    private static final int KEY_SIZE = 256;
    private static final int NONCE_SIZE = 12;
    private static final int TAG_SIZE = 128;

    // Generate a secure AES key
    public static String generateKey() throws Exception {

        KeyGenerator keyGenerator =
                KeyGenerator.getInstance("AES");

        keyGenerator.init(KEY_SIZE);

        SecretKey key = keyGenerator.generateKey();

        return Base64.getEncoder()
                .encodeToString(key.getEncoded());
    }

    // Encrypt data using AES-GCM
    public static String encrypt(String data, String encodedKey)
            throws Exception {

        byte[] keyBytes =
                Base64.getDecoder().decode(encodedKey);

        SecretKeySpec key =
                new SecretKeySpec(keyBytes, "AES");

        byte[] nonce = new byte[NONCE_SIZE];

        new SecureRandom().nextBytes(nonce);

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");

        GCMParameterSpec spec =
                new GCMParameterSpec(TAG_SIZE, nonce);

        cipher.init(Cipher.ENCRYPT_MODE, key, spec);

        byte[] encrypted =
                cipher.doFinal(data.getBytes("UTF-8"));

        byte[] combined = new byte[nonce.length + encrypted.length];

        System.arraycopy(nonce, 0, combined, 0, nonce.length);
        System.arraycopy(encrypted, 0, combined, nonce.length,
                encrypted.length);

        return Base64.getEncoder().encodeToString(combined);
    }

    // Decrypt encrypted data
    public static String decrypt(String encryptedData, String encodedKey)
            throws Exception {

        byte[] combined =
                Base64.getDecoder().decode(encryptedData);

        byte[] nonce = new byte[NONCE_SIZE];

        System.arraycopy(combined, 0, nonce, 0, NONCE_SIZE);

        byte[] encrypted = new byte[combined.length - NONCE_SIZE];

        System.arraycopy(combined, NONCE_SIZE, encrypted, 0,
                encrypted.length);

        SecretKeySpec key = new SecretKeySpec(
                Base64.getDecoder().decode(encodedKey), "AES");

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");

        GCMParameterSpec spec =
                new GCMParameterSpec(TAG_SIZE, nonce);

        cipher.init(Cipher.DECRYPT_MODE, key, spec);

        byte[] decrypted = cipher.doFinal(encrypted);

        return new String(decrypted, "UTF-8");
    }
}

