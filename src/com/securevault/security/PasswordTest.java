
package com.securevault.security;

public class PasswordTest {

    public static void main(String[] args) throws Exception {

        String password = "MyPassword123";

        // Generate a random salt
        String salt = PasswordUtil.generateSalt();

        // Hash the password
        String hash = PasswordUtil.hashPassword(password, salt);

        System.out.println("Generated Salt: " + salt);
        System.out.println("Password Hash: " + hash);

        // Test correct password
        boolean correct = PasswordUtil.verifyPassword(
                password, salt, hash);

        System.out.println("Correct password: " + correct);

        // Test incorrect password
        boolean incorrect = PasswordUtil.verifyPassword(
                "WrongPassword", salt, hash);

        System.out.println("Wrong password: " + incorrect);
    }
}
