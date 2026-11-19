package com.example.l2_rbpo.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Component
public class JwtService {

    private final SecretKey key;
    private final long accessMinutes;
    private final long refreshDays;

    public JwtService(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.access-minutes}") long accessMinutes,
            @Value("${jwt.refresh-days}") long refreshDays
    ) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessMinutes = accessMinutes;
        this.refreshDays = refreshDays;
    }

    public String createAccessToken(String username) {
        return buildToken(username, "access", Duration.ofMinutes(accessMinutes));
    }

    public String createRefreshToken(String username) {
        return buildToken(username, "refresh", Duration.ofDays(refreshDays));
    }

    private String buildToken(String username, String type, Duration lifetime) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(username)
                .id(UUID.randomUUID().toString())
                .claim("type", type)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(lifetime)))
                .signWith(key, Jwts.SIG.HS256)
                .compact();
    }

    public Claims validateAccess(String token) {
        return validate(token, "access");
    }

    public Claims validateRefresh(String token) {
        return validate(token, "refresh");
    }

    private Claims validate(String token, String expectedType) {
        Jws<Claims> jws = Jwts.parser().verifyWith(key).build().parseSignedClaims(token);

        if (!"HS256".equals(jws.getHeader().getAlgorithm())) {
            throw new JwtException("Wrong algorithm");
        }

        Claims claims = jws.getPayload();

        if (claims.getSubject() == null || claims.getId() == null
                || claims.getExpiration() == null || claims.getIssuedAt() == null) {
            throw new JwtException("Missing claims");
        }

        if (!expectedType.equals(claims.get("type", String.class))) {
            throw new JwtException("Wrong token type");
        }

        return claims;
    }
}