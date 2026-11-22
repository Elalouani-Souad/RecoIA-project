package com.recoia.user.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {

    // Récupérer la clé secrète depuis application.yaml
    @Value("${jwt.secret}")
    private String secret;

    // Récupérer la durée de validité du token
    @Value("${jwt.expiration}")
    private long expiration;

    // Convertir la clé secrète en clé cryptographique
    private SecretKey getSigningKey() {
        byte[] keyBytes = java.util.Base64.getDecoder().decode(secret);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    // Générer un token JWT pour un utilisateur
    public String generateToken(String email, String role) {

        Date now = new Date();

        return Jwts.builder()
                .subject(email)
                .claim("role", role)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expiration))
                .signWith(getSigningKey())
                .compact();
    }

    // Extraire l'email contenu dans le token
    public String extractEmail(String token) {
        return extractAllClaims(token).getSubject();
    }

    // Vérifier la signature et la validité du token
    public boolean isTokenValid(String token, String email) {
        String tokenEmail = extractEmail(token);

        return tokenEmail.equals(email)
                && extractAllClaims(token).getExpiration().after(new Date());
    }

    // Extraire les informations (Claims) du token
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    //récupère la valeur de la propriété role
    public String extractRole(String token) {
        return extractAllClaims(token).get("role", String.class);
    }
}
