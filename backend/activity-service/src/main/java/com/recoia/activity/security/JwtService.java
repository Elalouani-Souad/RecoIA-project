package com.recoia.activity.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Base64;

@Service
public class JwtService {

    private final SecretKey secretKey;

    public JwtService(@Value("${jwt.secret}") String secret) {  // Récupère la clé secrète depuis la configuration Spring.
        byte[] keyBytes = Base64.getDecoder().decode(secret); // Décode la clé secrète.
        this.secretKey = Keys.hmacShaKeyFor(keyBytes);
    }

    // Extraire les informations du token
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)  // Vérifie la signature du JWT.
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    // Extraire l'email (Récupère l'email du propriétaire du token)
    public String extractEmail(String token) {
        return extractAllClaims(token).getSubject();
    }

    // Extraire le rôle
    public String extractRole(String token) {
        return extractAllClaims(token).get("role", String.class);
    }

    // Vérifier la validité du token(Vérifie que le token est correctement signé et non expiré)
    public boolean isTokenValid(String token) {
        try {
            extractAllClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}