package com.attendance.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Password Hasher Utility
 * Run this to generate BCrypt hashes for database
 * 
 * Usage:
 * java com.attendance.util.PasswordHasherUtil
 */
public class PasswordHasherUtil {

    public static void main(String[] args) {
        PasswordEncoder encoder = new BCryptPasswordEncoder();
        
        String password = "admin123";
        String hash = encoder.encode(password);
        
        System.out.println("========================================");
        System.out.println("Password Hasher Utility");
        System.out.println("========================================");
        System.out.println("Plain Password: " + password);
        System.out.println("BCrypt Hash: " + hash);
        System.out.println("========================================");
        System.out.println("");
        System.out.println("Use this hash in your SQL INSERT statements:");
        System.out.println("INSERT INTO users (username, password_hash, ...) VALUES");
        System.out.println("('admin', '" + hash + "', ...);");
        System.out.println("========================================");
        
        // Generate for all default users
        System.out.println("\n📝 Default User Hashes:\n");
        
        String[] passwords = {"admin123", "admin123", "admin123"};
        String[] usernames = {"admin", "navals_admin", "springfield_admin"};
        
        for (int i = 0; i < usernames.length; i++) {
            String hashed = encoder.encode(passwords[i]);
            System.out.println(usernames[i] + " (password: " + passwords[i] + ")");
            System.out.println("Hash: " + hashed);
            System.out.println();
        }
    }
}