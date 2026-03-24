package com.hotpot.frank.auth.test;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordTest {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        String[] passwords = {"admin", "admin123", "123456", "password"};
        
        for (String pwd : passwords) {
            String encoded = encoder.encode(pwd);
            System.out.println("Password: " + pwd);
            System.out.println("Encoded: " + encoded);
            System.out.println();
        }
        
        String storedHash = "$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi";
        System.out.println("Testing stored hash: " + storedHash);
        for (String pwd : passwords) {
            boolean matches = encoder.matches(pwd, storedHash);
            System.out.println("Password '" + pwd + "' matches: " + matches);
        }
    }
}
