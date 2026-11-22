package com.recoia.catalog.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secret;

    // Transformer la clé Base64 en clé cryptographique
    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    // Extraire toutes les informations du token
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    // Récupérer l'email
    public String extractEmail(String token) {
        return extractAllClaims(token).getSubject();
    }

    // Récupérer le rôle
    public String extractRole(String token) {
        return extractAllClaims(token).get("role", String.class);
    }

    // Vérifier la validité et l'expiration du token
    public boolean isTokenValid(String token) {
        Claims claims = extractAllClaims(token);

        return claims.getExpiration() != null
                && claims.getExpiration().after(new Date());
    }
}
// son role : vérifie le token et extrait les informations.