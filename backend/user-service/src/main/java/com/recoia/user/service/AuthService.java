package com.recoia.user.service;

import com.recoia.user.dto.AuthResponse;
import com.recoia.user.dto.LoginRequest;
import com.recoia.user.dto.RegisterRequest;
import com.recoia.user.entity.User;
import com.recoia.user.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
// import com.recoia.user.service.JwtService;

import java.time.LocalDateTime;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,JwtService jwtService) {

        this.userRepository = userRepository;    // permet d'accéder aux utilisateurs dans MySQL
        this.passwordEncoder = passwordEncoder;  // permet de hacher et de vérifier les mots de passe.
        this.jwtService = jwtService;
    }

    // la logique d'inscription //
    public AuthResponse register(RegisterRequest request) {

        // Vérifier les champs obligatoires
        if (request.getUsername() == null ||
            request.getUsername().isBlank() ||
            request.getEmail() == null ||
            request.getEmail().isBlank() ||
            request.getPassword() == null ||
            request.getPassword().isBlank() ||
            request.getConfirmPassword() == null ||
            request.getConfirmPassword().isBlank()) {

            throw new RuntimeException("Tous les champs sont obligatoires.");
        }

        // Vérifier la correspondance des mots de passe
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new RuntimeException("Les mots de passe ne correspondent pas.");
        }

        // Vérifier si l'email existe déjà
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Cette adresse email est déjà utilisée.");
        }

        // Créer le nouvel utilisateur
        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role("STUDENT")
                .createdAt(LocalDateTime.now())
                .build();

        // Enregistrer l'utilisateur dans MySQL
        User savedUser = userRepository.save(user);

        // Préparer la réponse destinée à Angular sans inclure le mot de passe.
        return AuthResponse.builder()
                .message("Votre compte a été créé avec succès.")
                .userId(savedUser.getId())
                .username(savedUser.getUsername())
                .email(savedUser.getEmail())
                .role(savedUser.getRole())
                .build();
    }

    
    public AuthResponse login(LoginRequest request) {

        // Vérifier les champs obligatoires
        if (request.getEmail() == null ||
            request.getEmail().isBlank() ||
            request.getPassword() == null ||
            request.getPassword().isBlank()) {

            throw new RuntimeException("Email et mot de passe obligatoires.");
        }

        // Rechercher l'utilisateur par email
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new RuntimeException("Email ou mot de passe incorrect."));

        // Vérifier le mot de passe avec BCrypt
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Email ou mot de passe incorrect.");
        }
        // Générer un token JWT pour l'utilisateur connecté
        String token = jwtService.generateToken(
                user.getEmail(),
                user.getRole()
        );

        // Préparer la réponse
        return AuthResponse.builder()
                .message("Connexion réussie !")
                .userId(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole())
                .token(token)
                .build();
    }

}
