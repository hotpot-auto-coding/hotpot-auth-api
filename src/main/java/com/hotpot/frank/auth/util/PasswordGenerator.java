package com.hotpot.frank.auth.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordGenerator {

    private static final Logger logger = LoggerFactory.getLogger(PasswordGenerator.class);

    public static void main(String[] args) {
        if (args.length == 0) {
            logger.info("Usage: java PasswordGenerator <password>");
            logger.info("Example: java PasswordGenerator 123456");
            return;
        }

        String password = args[0];
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String encodedPassword = encoder.encode(password);

        logger.info("Original password: {}", password);
        logger.info("BCrypt encoded: {}", encodedPassword);
        logger.info("SQL UPDATE statement:");
        logger.info("UPDATE sys_user SET password = '{}' WHERE username = 'admin';", encodedPassword);
    }
}
