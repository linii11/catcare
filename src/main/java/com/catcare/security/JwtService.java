package com.catcare.security;

import com.catcare.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;

@Service
public class JwtService {

    @Value("${security.jwt.secret:catcare-jwt-secret-please-change-this-to-at-least-32-bytes}")
    private String secret;

    @Value("${security.jwt.expire-seconds:604800}")
    private long expireSeconds;

    public String generateToken(User user) {
        Instant now = Instant.now();
        Instant exp = now.plusSeconds(Math.max(expireSeconds, 3600));
        return Jwts.builder()
                .subject(user.getUsername())
                .claim("uid", user.getId())
                .claim("role", user.getRole())
                .issuedAt(Date.from(now))
                .expiration(Date.from(exp))
                .signWith(secretKey())
                .compact();
    }

    public Optional<Long> parseUserId(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(secretKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            Object uid = claims.get("uid");
            if (uid instanceof Integer i) return Optional.of(i.longValue());
            if (uid instanceof Long l) return Optional.of(l);
            if (uid instanceof String s) return Optional.of(Long.parseLong(s));
            return Optional.empty();
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    private SecretKey secretKey() {
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            byte[] padded = new byte[32];
            System.arraycopy(bytes, 0, padded, 0, bytes.length);
            for (int i = bytes.length; i < 32; i++) padded[i] = 'x';
            bytes = padded;
        }
        return Keys.hmacShaKeyFor(bytes);
    }
}
