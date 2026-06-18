package com.starter.api.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Map;
import java.util.UUID;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.access-expire}")
    private int accessExpireMinutes;

    @Value("${jwt.refresh-expire}")
    private int refreshExpireMinutes;

    private SecretKey key() {
        byte[] keyBytes = secret.getBytes();
        if (keyBytes.length < 32) {
            byte[] padded = new byte[32];
            System.arraycopy(keyBytes, 0, padded, 0, keyBytes.length);
            return Keys.hmacShaKeyFor(padded);
        }
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateAccessToken(String userId, boolean isRoot) {
        return Jwts.builder()
                .id(UUID.randomUUID().toString())
                .claims(Map.of("user_id", userId, "is_root", isRoot))
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + (long) accessExpireMinutes * 60 * 1000))
                .signWith(key())
                .compact();
    }

    public String generateRefreshToken(String userId) {
        return Jwts.builder()
                .id(UUID.randomUUID().toString())
                .claim("user_id", userId)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + (long) refreshExpireMinutes * 60 * 1000))
                .signWith(key())
                .compact();
    }

    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(key())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public int getAccessExpireSeconds() {
        return accessExpireMinutes * 60;
    }
}
