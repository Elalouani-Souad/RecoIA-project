package com.recoia.user.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponse {

    private String message;

    private Long userId;

    private String username;

    private String email;

    private String role;
    // Token JWT envoyé après une connexion réussie
    private String token;
}
// représentera les données renvoyées par Spring Boot vers Angular après une connexion réussie.