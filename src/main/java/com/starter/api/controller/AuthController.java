package com.starter.api.controller;

import com.starter.api.dto.request.*;
import com.starter.api.dto.response.ApiResponse;
import com.starter.api.security.UserPrincipal;
import com.starter.api.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest req) {
        var user = authService.register(req);
        return ApiResponse.created("Registration successful", user);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req) {
        var result = authService.login(req);
        return ApiResponse.ok("Login successful", result);
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@AuthenticationPrincipal UserPrincipal principal) {
        authService.logout(principal.getUserId());
        return ApiResponse.ok("Logged out successfully", null);
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@Valid @RequestBody RefreshTokenRequest req) {
        var result = authService.refresh(req);
        return ApiResponse.ok("Token refreshed", result);
    }

    @PostMapping("/revoke")
    public ResponseEntity<?> revokeToken(@AuthenticationPrincipal UserPrincipal principal,
                                          @Valid @RequestBody RevokeTokenRequest req) {
        authService.revokeToken(principal.getUserId(), req);
        return ApiResponse.ok("Token revoked", null);
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@Valid @RequestBody ForgotPasswordRequest req) {
        authService.forgotPassword(req);
        return ApiResponse.ok("If the email exists, a reset link has been sent", null);
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@Valid @RequestBody ResetPasswordRequest req) {
        authService.resetPassword(req);
        return ApiResponse.ok("Password reset successful", null);
    }

    @GetMapping("/verify-email")
    public ResponseEntity<?> verifyEmail(@RequestParam String token) {
        authService.verifyEmail(token);
        return ApiResponse.ok("Email verified successfully", null);
    }

    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@AuthenticationPrincipal UserPrincipal principal,
                                             @Valid @RequestBody ChangePasswordRequest req) {
        authService.changePassword(principal.getUserId(), req);
        return ApiResponse.ok("Password changed successfully", null);
    }

    @PostMapping("/oauth/google")
    public ResponseEntity<?> oauthGoogle(@Valid @RequestBody OAuthRequest req) {
        var result = authService.oauthGoogle(req);
        return ApiResponse.ok("Google OAuth successful", result);
    }

    @PostMapping("/oauth/facebook")
    public ResponseEntity<?> oauthFacebook(@Valid @RequestBody OAuthRequest req) {
        var result = authService.oauthFacebook(req);
        return ApiResponse.ok("Facebook OAuth successful", result);
    }
}
