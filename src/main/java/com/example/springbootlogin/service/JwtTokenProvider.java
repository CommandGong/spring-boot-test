package com.example.springbootlogin.service;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.Optional;

@Service
public class JwtTokenProvider {
    private final Key key;
    private final long lifetime;
    private final JwtParser parser;

    public JwtTokenProvider(@Value("${jwt.secret}") String secret,
                            @Value("${jwt.expiration}") long lifetime) {
        key = secret.isBlank() ? Keys.secretKeyFor(SignatureAlgorithm.HS256)
                : Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.lifetime = lifetime;
        parser = Jwts.parserBuilder().setSigningKey(key).build();
    }

    public String generateToken(String username) {
        Date now = new Date();
        return Jwts.builder().setSubject(username).setIssuedAt(now)
                .setExpiration(new Date(now.getTime() + lifetime))
                .signWith(key, SignatureAlgorithm.HS256).compact();
    }

    public Optional<String> subject(String token) {
        try {
            Claims claims = parser.parseClaimsJws(token).getBody();
            return claims.getExpiration() == null ? Optional.empty() : Optional.ofNullable(claims.getSubject());
        } catch (JwtException | IllegalArgumentException invalid) {
            return Optional.empty();
        }
    }
}
