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

            @Value("${jwt.admin.secret}")
            String secret,

            @Value("${jwt.admin.expiration}")
            long expiration
    ) {

        this.secretKey =
                Keys.hmacShaKeyFor(
                        secret.getBytes(
                                StandardCharsets.UTF_8
                        )
                );

        this.expiration =
                expiration;
    }


    public String generateAdminToken(
            Long userId,
            String username
    ) {

        Date now =
                new Date();

        Date expiry =
                new Date(
                        now.getTime()
                                + expiration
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


    public Claims extractClaims(
            String token
    ) {

        return Jwts.parser()

                .verifyWith(secretKey)

                .build()

                .parseSignedClaims(token)

                .getPayload();
    }


    public Long extractUserId(
            String token
    ) {

        return Long.valueOf(

                extractClaims(token)
                        .getSubject()
        );
    }


    public String extractUsername(
            String token
    ) {

        return extractClaims(token)
                .get(
                        "username",
                        String.class
                );
    }


    public boolean isTokenValid(
            String token
    ) {

        try {

            Claims claims =
                    extractClaims(token);


            String type =
                    claims.get(
                            "type",
                            String.class
                    );


            if (!"ADMIN".equals(type)) {

                return false;
            }


            return claims
                    .getExpiration()
                    .after(
                            new Date()
                    );

        } catch (Exception e) {

            return false;
        }
    }
}