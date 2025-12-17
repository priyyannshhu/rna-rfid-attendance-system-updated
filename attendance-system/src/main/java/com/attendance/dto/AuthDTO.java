package com.attendance.dto;

import com.attendance.model.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Authentication DTOs
 */
public class AuthDTO {

    /**
     * Login Request
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LoginRequest {
        @NotBlank(message = "Username is required")
        private String username;

        @NotBlank(message = "Password is required")
        private String password;
    }

    /**
     * Login Response
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LoginResponse {
        private String token;
        private String refreshToken;
        private String type = "Bearer";
        private Long userId;
        private String username;
        private String fullName;
        private String email;
        private User.Role role;
        private Long schoolId;
        private String schoolName;
        private long expiresIn;

        public LoginResponse(
                String token,
                String refreshToken,
                Long userId,
                String username,
                String fullName,
                String email,
                User.Role role,
                Long schoolId,
                String schoolName,
                long expiresIn
        ) {
            this.token = token;
            this.refreshToken = refreshToken;
            this.userId = userId;
            this.username = username;
            this.fullName = fullName;
            this.email = email;
            this.role = role;
            this.schoolId = schoolId;
            this.schoolName = schoolName;
            this.expiresIn = expiresIn;
        }
    }

    /**
     * Register Request
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RegisterRequest {
        @NotBlank(message = "Username is required")
        @Size(min = 3, max = 100, message = "Username must be between 3 and 100 characters")
        private String username;

        @NotBlank(message = "Password is required")
        @Size(min = 6, message = "Password must be at least 6 characters")
        private String password;

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        private String email;

        @NotBlank(message = "Full name is required")
        private String fullName;

        private User.Role role = User.Role.SCHOOL_ADMIN;
        private Long schoolId;
    }

    /**
     * Password Change Request
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PasswordChangeRequest {
        @NotBlank(message = "Current password is required")
        private String currentPassword;

        @NotBlank(message = "New password is required")
        @Size(min = 6, message = "Password must be at least 6 characters")
        private String newPassword;
    }

    /**
     * Refresh Token Request
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RefreshTokenRequest {
        @NotBlank(message = "Refresh token is required")
        private String refreshToken;
    }

    /**
     * Generic API Response
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ApiResponse {
        private boolean success;
        private String message;
        private Object data;

        public ApiResponse(boolean success, String message) {
            this.success = success;
            this.message = message;
        }
    }
}