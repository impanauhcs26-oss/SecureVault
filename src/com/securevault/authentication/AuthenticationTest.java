
package com.securevault.authentication;

public class AuthenticationTest {

    public static void main(String[] args) {

        UserDAO userDAO = new UserDAO();
        LoginDAO loginDAO = new LoginDAO();

        // Register a new user
        System.out.println("---- REGISTRATION ----");

        userDAO.registerUser("testuser", "SecurePass123");

        // Test correct login
        System.out.println("\n---- CORRECT LOGIN ----");

        loginDAO.loginUser("testuser", "SecurePass123");

        // Test incorrect login
        System.out.println("\n---- INCORRECT LOGIN ----");

        loginDAO.loginUser("testuser", "WrongPassword");
    }
}
