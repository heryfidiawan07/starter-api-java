package com.starter.api.service;

import com.starter.api.domain.entity.*;
import com.starter.api.domain.repository.*;
import com.starter.api.dto.request.*;
import com.starter.api.security.JwtUtil;
import com.starter.api.util.MailService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final SocialAccountRepository socialAccountRepository;
    private final JwtUtil jwtUtil;
    private final MailService mailService;
    private final RestTemplate restTemplate;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Value("${email.verification-required:false}")
    private boolean emailVerificationRequired;

    @Value("${jwt.refresh-expire:10080}")
    private int refreshExpireMinutes;

    @Value("${google.client-id:}")
    private String googleClientId;

    @Value("${google.client-secret:}")
    private String googleClientSecret;

    @Value("${facebook.client-id:}")
    private String facebookClientId;

    @Value("${facebook.client-secret:}")
    private String facebookClientSecret;

    public record TokenPair(String accessToken, String refreshToken, int expiresIn) {}

    @Transactional
    public User register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new IllegalArgumentException("Email already taken");
        }
        if (req.getUsername() != null && !req.getUsername().isBlank()
                && userRepository.existsByUsername(req.getUsername())) {
            throw new IllegalArgumentException("Username already taken");
        }
        User user = new User();
        user.setName(req.getName());
        user.setEmail(req.getEmail());
        user.setUsername(req.getUsername() != null ? req.getUsername() : "");
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setIsRoot(false);
        user.setIsActive(true);
        user.setEmailVerified(!emailVerificationRequired);
        User saved = userRepository.save(user);

        if (emailVerificationRequired) {
            String token = UUID.randomUUID().toString();
            PasswordResetToken vt = new PasswordResetToken();
            vt.setUserId(saved.getId());
            vt.setToken(token);
            vt.setExpiresAt(LocalDateTime.now().plusHours(24));
            passwordResetTokenRepository.save(vt);
            mailService.sendVerificationEmail(saved.getEmail(), saved.getName(), token);
        }
        return saved;
    }

    public Map<String, Object> login(LoginRequest req) {
        User user = userRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));
        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid credentials");
        }
        if (Boolean.FALSE.equals(user.getIsActive())) {
            throw new IllegalStateException("Account is inactive");
        }
        if (emailVerificationRequired && Boolean.FALSE.equals(user.getEmailVerified())) {
            throw new IllegalStateException("Email not verified");
        }
        TokenPair tokens = generateTokens(user);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("user", user);
        result.put("access_token", tokens.accessToken());
        result.put("refresh_token", tokens.refreshToken());
        result.put("expires_in", tokens.expiresIn());
        return result;
    }

    @Transactional
    public void logout(String userId) {
        refreshTokenRepository.revokeAllByUserId(userId, LocalDateTime.now());
    }

    @Transactional
    public Map<String, Object> refresh(RefreshTokenRequest req) {
        RefreshToken rt = refreshTokenRepository.findByToken(req.getRefreshToken())
                .orElseThrow(() -> new IllegalArgumentException("Invalid refresh token"));
        if (!rt.isValid()) {
            throw new IllegalArgumentException("Refresh token expired or revoked");
        }
        User user = userRepository.findById(rt.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        rt.setRevokedAt(LocalDateTime.now());
        refreshTokenRepository.save(rt);
        TokenPair tokens = generateTokens(user);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("access_token", tokens.accessToken());
        result.put("refresh_token", tokens.refreshToken());
        result.put("expires_in", tokens.expiresIn());
        return result;
    }

    @Transactional
    public void revokeToken(String userId, RevokeTokenRequest req) {
        RefreshToken rt = refreshTokenRepository.findByToken(req.getRefreshToken())
                .orElseThrow(() -> new IllegalArgumentException("Token not found"));
        if (!rt.getUserId().equals(userId)) {
            throw new IllegalArgumentException("Token not found");
        }
        rt.setRevokedAt(LocalDateTime.now());
        refreshTokenRepository.save(rt);
    }

    @Transactional
    public void forgotPassword(ForgotPasswordRequest req) {
        userRepository.findByEmail(req.getEmail()).ifPresent(user -> {
            String token = UUID.randomUUID().toString();
            PasswordResetToken prt = new PasswordResetToken();
            prt.setUserId(user.getId());
            prt.setToken(token);
            prt.setExpiresAt(LocalDateTime.now().plusHours(1));
            passwordResetTokenRepository.save(prt);
            mailService.sendPasswordResetEmail(user.getEmail(), user.getName(), token);
        });
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest req) {
        PasswordResetToken prt = passwordResetTokenRepository.findByToken(req.getToken())
                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired token"));
        if (!prt.isValid()) {
            throw new IllegalArgumentException("Token expired or already used");
        }
        User user = userRepository.findById(prt.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        user.setPassword(passwordEncoder.encode(req.getNewPassword()));
        userRepository.save(user);
        prt.setUsedAt(LocalDateTime.now());
        passwordResetTokenRepository.save(prt);
    }

    @Transactional
    public void verifyEmail(String token) {
        PasswordResetToken vt = passwordResetTokenRepository.findByToken(token)
                .orElseThrow(() -> new IllegalArgumentException("Invalid verification token"));
        if (!vt.isValid()) {
            throw new IllegalArgumentException("Token expired or already used");
        }
        User user = userRepository.findById(vt.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        user.setEmailVerified(true);
        userRepository.save(user);
        vt.setUsedAt(LocalDateTime.now());
        passwordResetTokenRepository.save(vt);
    }

    @Transactional
    public void changePassword(String userId, ChangePasswordRequest req) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (!passwordEncoder.matches(req.getCurrentPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }
        user.setPassword(passwordEncoder.encode(req.getNewPassword()));
        userRepository.save(user);
        refreshTokenRepository.revokeAllByUserId(userId, LocalDateTime.now());
    }

    @Transactional
    public Map<String, Object> oauthGoogle(OAuthRequest req) {
        Map<String, Object> profile = fetchGoogleProfile(req.getToken());
        String socialId = (String) profile.get("id");
        String email = (String) profile.get("email");
        String name = (String) profile.get("name");
        return handleOAuth("google", socialId, email, name);
    }

    @Transactional
    public Map<String, Object> oauthFacebook(OAuthRequest req) {
        Map<String, Object> profile = fetchFacebookProfile(req.getToken());
        String socialId = (String) profile.get("id");
        String email = (String) profile.get("email");
        String name = (String) profile.get("name");
        return handleOAuth("facebook", socialId, email, name);
    }

    private Map<String, Object> handleOAuth(String provider, String socialId, String email, String name) {
        Optional<SocialAccount> existing = socialAccountRepository.findByProviderAndProviderId(provider, socialId);
        User user;
        if (existing.isPresent()) {
            user = userRepository.findById(existing.get().getUserId())
                    .orElseThrow(() -> new IllegalStateException("User not found"));
        } else {
            User u = userRepository.findByEmail(email).orElse(null);
            if (u == null) {
                u = new User();
                u.setName(name);
                u.setEmail(email);
                u.setUsername(email.split("@")[0] + "_" + UUID.randomUUID().toString().substring(0, 6));
                u.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
                u.setIsRoot(false);
                u.setIsActive(true);
                u.setEmailVerified(true);
                u = userRepository.save(u);
            }
            SocialAccount sa = new SocialAccount();
            sa.setUserId(u.getId());
            sa.setProvider(provider);
            sa.setProviderId(socialId);
            socialAccountRepository.save(sa);
            user = u;
        }
        TokenPair tokens = generateTokens(user);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("user", user);
        result.put("access_token", tokens.accessToken());
        result.put("refresh_token", tokens.refreshToken());
        result.put("expires_in", tokens.expiresIn());
        return result;
    }

    private TokenPair generateTokens(User user) {
        String accessToken = jwtUtil.generateAccessToken(user.getId(), Boolean.TRUE.equals(user.getIsRoot()));
        String refreshTokenValue = jwtUtil.generateRefreshToken(user.getId());
        RefreshToken rt = new RefreshToken();
        rt.setUserId(user.getId());
        rt.setToken(refreshTokenValue);
        rt.setExpiresAt(LocalDateTime.now().plusMinutes(refreshExpireMinutes));
        refreshTokenRepository.save(rt);
        return new TokenPair(accessToken, refreshTokenValue, jwtUtil.getAccessExpireSeconds());
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> fetchGoogleProfile(String accessToken) {
        String url = "https://www.googleapis.com/oauth2/v2/userinfo?access_token=" + accessToken;
        return restTemplate.getForObject(url, Map.class);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> fetchFacebookProfile(String accessToken) {
        String url = "https://graph.facebook.com/me?fields=id,name,email&access_token=" + accessToken;
        return restTemplate.getForObject(url, Map.class);
    }
}
