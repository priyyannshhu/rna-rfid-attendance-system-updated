package com.attendance.controller;

import com.attendance.dto.AuthDTO;
import com.attendance.model.User;
import com.attendance.security.JwtTokenProvider;
import com.attendance.service.AuthenticationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * Authentication Controller
 * Handles login, logout, token refresh
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class AuthenticationController {

    private final AuthenticationManager authenticationManager;
    private final AuthenticationService authenticationService;
    private final JwtTokenProvider tokenProvider;

    /**
     * Login endpoint
     * POST /api/auth/login
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody AuthDTO.LoginRequest loginRequest) {
        log.info("🔐 Login attempt for user: {}", loginRequest.getUsername());

        try {
            // Authenticate user
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername(),
                            loginRequest.getPassword()
                    )
            );

            // Get user details
            User user = authenticationService.authenticateUser(
                    loginRequest.getUsername(),
                    loginRequest.getPassword()
            );

            // Generate tokens
            String token = tokenProvider.generateToken(authentication);
            String refreshToken = tokenProvider.generateRefreshToken(user.getUsername());

            // Prepare response
            AuthDTO.LoginResponse response = new AuthDTO.LoginResponse(
                    token,
                    refreshToken,
                    user.getId(),
                    user.getUsername(),
                    user.getFullName(),
                    user.getEmail(),
                    user.getRole(),
                    user.getSchoolId(),
                    user.getSchool() != null ? user.getSchool().getSchoolName() : null,
                    tokenProvider.getExpirationTime()
            );

            log.info("✅ User logged in successfully: {} (Role: {})", 
                    user.getUsername(), user.getRole());

            return ResponseEntity.ok(response);

        } catch (AuthenticationException e) {
            log.error("❌ Authentication failed for user: {}", loginRequest.getUsername());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new AuthDTO.ApiResponse(false, "Invalid username or password"));
        } catch (Exception e) {
            log.error("❌ Login error: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new AuthDTO.ApiResponse(false, "An error occurred during login"));
        }
    }

    /**
     * Get current user info
     * GET /api/auth/me
     */
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(@AuthenticationPrincipal User user) {
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new AuthDTO.ApiResponse(false, "Not authenticated"));
        }

        log.info("📋 Current user info requested: {}", user.getUsername());

        return ResponseEntity.ok(new AuthDTO.ApiResponse(
                true,
                "User details retrieved",
                user
        ));
    }

    /**
     * Refresh token
     * POST /api/auth/refresh
     */
    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(
            @Valid @RequestBody AuthDTO.RefreshTokenRequest request
    ) {
        try {
            String refreshToken = request.getRefreshToken();

            if (!tokenProvider.validateToken(refreshToken)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new AuthDTO.ApiResponse(false, "Invalid refresh token"));
            }

            String username = tokenProvider.getUsernameFromToken(refreshToken);
            User user = authenticationService.getUserByUsername(username);

            // Generate new tokens
            String newToken = tokenProvider.generateToken(username);
            String newRefreshToken = tokenProvider.generateRefreshToken(username);

            AuthDTO.LoginResponse response = new AuthDTO.LoginResponse(
                    newToken,
                    newRefreshToken,
                    user.getId(),
                    user.getUsername(),
                    user.getFullName(),
                    user.getEmail(),
                    user.getRole(),
                    user.getSchoolId(),
                    user.getSchool() != null ? user.getSchool().getSchoolName() : null,
                    tokenProvider.getExpirationTime()
            );

            log.info("🔄 Token refreshed for user: {}", username);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("❌ Token refresh error: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new AuthDTO.ApiResponse(false, "Failed to refresh token"));
        }
    }

    /**
     * Change password
     * POST /api/auth/change-password
     */
    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody AuthDTO.PasswordChangeRequest request
    ) {
        try {
            authenticationService.updatePassword(
                    user.getUsername(),
                    request.getCurrentPassword(),
                    request.getNewPassword()
            );

            log.info("🔑 Password changed for user: {}", user.getUsername());

            return ResponseEntity.ok(
                    new AuthDTO.ApiResponse(true, "Password changed successfully")
            );

        } catch (RuntimeException e) {
            log.error("❌ Password change failed: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new AuthDTO.ApiResponse(false, e.getMessage()));
        }
    }

    /**
     * Logout (client-side token removal)
     * POST /api/auth/logout
     */
    @PostMapping("/logout")
    public ResponseEntity<?> logout(@AuthenticationPrincipal User user) {
        if (user != null) {
            log.info("👋 User logged out: {}", user.getUsername());
        }

        return ResponseEntity.ok(
                new AuthDTO.ApiResponse(true, "Logged out successfully")
        );
    }

    /**
     * Health check
     * GET /api/auth/health
     */
    @GetMapping("/health")
    public ResponseEntity<?> healthCheck() {
        return ResponseEntity.ok(new AuthDTO.ApiResponse(
                true,
                "Authentication service is running"
        ));
    }
}