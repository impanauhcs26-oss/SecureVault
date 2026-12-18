
package com.securevault.security;

public class EncryptionTest {

    public static void main(String[] args) throws Exception {

        String original = "MySecretPassword123";

        // Generate encryption key
        String key = EncryptionUtil.generateKey();

        // Encrypt the password
        String encrypted = EncryptionUtil.encrypt(original, key);

        // Decrypt the password
        String decrypted = EncryptionUtil.decrypt(encrypted, key);

        System.out.println("Original: " + original);
        System.out.println("Encrypted: " + encrypted);
        System.out.println("Decrypted: " + decrypted);

        System.out.println(
            "Encryption test: " + original.equals(decrypted)
        );
    }
}
