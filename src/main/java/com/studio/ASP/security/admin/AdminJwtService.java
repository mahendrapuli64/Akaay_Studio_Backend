package com.studio.ASP.security.admin;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class AdminJwtService {

    private final SecretKey secretKey;
    private final long expiration;

    public AdminJwtService(
            @Value("${jwt.admin.secret}") String secret,
            @Value("${jwt.admin.expiration}") long expiration
    ) {

        this.secretKey = Keys.hmacShaKeyFor(
                secret.getBytes(StandardCharsets.UTF_8)
        );

        this.expiration = expiration;
    }


    /**
     * Generate ADMIN JWT
     */
    public String generateAdminToken(
            Long userId,
            String username
    ) {

        Date now = new Date();

        Date expiry = new Date(
                now.getTime() + expiration
        );

        return Jwts.builder()

                // User ID
                .subject(
                        String.valueOf(userId)
                )

                // Username
                .claim(
                        "username",
                        username
                )

                // Token type
                .claim(
                        "type",
                        "ADMIN"
                )

                .issuedAt(now)

                .expiration(expiry)

                .signWith(secretKey)

                .compact();
    }

    public String generateCustomerToken(
            String customerId
    ) {

        Date now = new Date();

        Date expiry = new Date(
                now.getTime() + expiration
        );

        return Jwts.builder()
                .subject(customerId)
                .claim("type", "CUSTOMER")
                .issuedAt(now)
                .expiration(expiry)
                .signWith(secretKey)
                .compact();
    }


    /**
     * Extract all claims
     */
    public Claims extractClaims(
            String token
    ) {

        return Jwts.parser()

                .verifyWith(secretKey)

                .build()

                .parseSignedClaims(token)

                .getPayload();
    }


    /**
     * Extract User ID
     *
     * JWT:
     *
     * "sub": "5"
     *
     * returns:
     *
     * 5L
     */
    public Long extractUserId(
            String token
    ) {

        String subject =
                extractClaims(token)
                        .getSubject();

        return Long.valueOf(subject);
    }


    /**
     * Extract username
     *
     * JWT:
     *
     * "username": "admin"
     */
    public String extractUsername(
            String token
    ) {

        return extractClaims(token)
                .get("username", String.class);
    }


    /**
     * Extract token type
     */
    public String extractType(
            String token
    ) {

        return extractClaims(token)
                .get("type", String.class);
    }


    /**
     * Extract role
     *
     * Currently role is NOT stored in your JWT.
     *
     * Therefore this method will return null
     * unless you add a role claim.
     */
    public String extractRole(
            String token
    ) {

        return extractClaims(token)
                .get("role", String.class);
    }


    /**
     * Validate JWT
     */
    public boolean isTokenValid(
            String token
    ) {

        try {

            Claims claims =
                    extractClaims(token);

            Date expirationDate =
                    claims.getExpiration();

            return expirationDate != null
                    && expirationDate.after(
                    new Date()
            );

        } catch (Exception e) {

            return false;
        }
    }
}