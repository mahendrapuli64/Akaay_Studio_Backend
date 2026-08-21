package com.studio.ASP.security.customer;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

@Service
public class CustomerJwtService {

    private final SecretKey secretKey;
    private final long expiration;

    public CustomerJwtService(
            @Value("${jwt.customer.secret}") String secret,
            @Value("${jwt.customer.expiration}") long expiration
    ) {

        this.secretKey = Keys.hmacShaKeyFor(
                secret.getBytes(StandardCharsets.UTF_8)
        );

        this.expiration = expiration;
    }

    /**
     * Generate customer JWT
     */
    public String generateCustomerToken() {

        Date now = new Date();

        Date expiry = new Date(
                now.getTime() + expiration
        );

        String customerId =
                UUID.randomUUID().toString();

        return Jwts.builder()

                /*
                 * Customer unique ID
                 */
                .subject(customerId)

                /*
                 * Token type
                 */
                .claim("type", "CUSTOMER")

                /*
                 * Token issued time
                 */
                .issuedAt(now)

                /*
                 * Token expiry
                 */
                .expiration(expiry)

                /*
                 * Sign using CUSTOMER secret
                 */
                .signWith(secretKey)

                .compact();
    }


    /**
     * Extract claims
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
     * Get customer ID
     */
    public String extractCustomerId(
            String token
    ) {

        return extractClaims(token)
                .getSubject();
    }


    /**
     * Get token type
     */
    public String extractType(
            String token
    ) {

        return extractClaims(token)
                .get("type", String.class);
    }


    /**
     * Validate customer JWT
     */
    public boolean isTokenValid(
            String token
    ) {

        try {

            Claims claims =
                    extractClaims(token);

            /*
             * Make sure this is
             * actually a CUSTOMER token.
             */
            String type =
                    claims.get(
                            "type",
                            String.class
                    );

            if (!"CUSTOMER".equals(type)) {
                return false;
            }

            /*
             * Check expiration
             */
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