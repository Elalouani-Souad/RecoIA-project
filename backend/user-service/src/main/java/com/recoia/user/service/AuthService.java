package com.recoia.user.service;

import com.recoia.user.dto.AuthResponse;
import com.recoia.user.dto.ChangePasswordRequest;
import com.recoia.user.dto.LoginRequest;
import com.recoia.user.dto.RegisterRequest;
import com.recoia.user.dto.UpdateUserRequest;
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

        // Vérifier la longueur minimale du mot de passe
        if (request.getPassword().length() < 8) {
            throw new RuntimeException(
                    "Le mot de passe doit contenir au moins 8 caractères.");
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
        // Générer un token JWT pour le nouvel utilisateur
        String token = jwtService.generateToken(
                savedUser.getEmail(),
                savedUser.getRole());

        // Préparer la réponse destinée à Angular
        return AuthResponse.builder()
                .message("Votre compte a été créé avec succès.")
                .userId(savedUser.getId())
                .username(savedUser.getUsername())
                .email(savedUser.getEmail())
                .role(savedUser.getRole())
                .token(token)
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

    // Modifier les informations personnelles de l'utilisateur connecté
    public AuthResponse updateUser(String currentEmail, UpdateUserRequest request) {

        // 1. Rechercher l'utilisateur connecté
        User user = userRepository.findByEmail(currentEmail)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable."));

        // 2. Vérifier les champs obligatoires
        if (request.getUsername() == null ||
                request.getUsername().isBlank() ||
                request.getEmail() == null ||
                request.getEmail().isBlank()) {

            throw new RuntimeException("Le nom d'utilisateur et l'email sont obligatoires.");
        }

        // 3. Vérifier si le nouvel email appartient à un autre utilisateur
        if (!user.getEmail().equalsIgnoreCase(request.getEmail()) &&
                userRepository.existsByEmail(request.getEmail())) {

            throw new RuntimeException("Cette adresse email est déjà utilisée.");
        }

        // 4. Modifier les informations
        user.setUsername(request.getUsername().trim());
        user.setEmail(request.getEmail().trim());

        // 5. Enregistrer les modifications dans MySQL
        // Enregistrer les modifications dans MySQL
        User updatedUser = userRepository.save(user);

        // Générer un nouveau JWT avec la nouvelle adresse email
        String token = jwtService.generateToken(
                updatedUser.getEmail(),
                updatedUser.getRole());

        // Préparer la réponse avec les informations actualisées
        return AuthResponse.builder()
                .message("Vos informations ont été mises à jour avec succès.")
                .userId(updatedUser.getId())
                .username(updatedUser.getUsername())
                .email(updatedUser.getEmail())
                .role(updatedUser.getRole())
                .token(token)
                .build();
    }

    // Modifier le mot de passe de l'utilisateur connecté
    public void changePassword(
            String currentEmail,
            ChangePasswordRequest request) {

        // 1. Rechercher l'utilisateur connecté
        User user = userRepository.findByEmail(currentEmail)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable."));

        // 2. Vérifier que tous les champs sont renseignés
        if (request.getCurrentPassword() == null ||
                request.getCurrentPassword().isBlank() ||
                request.getNewPassword() == null ||
                request.getNewPassword().isBlank() ||
                request.getConfirmNewPassword() == null ||
                request.getConfirmNewPassword().isBlank()) {

            throw new RuntimeException("Tous les champs sont obligatoires.");
        }

        // 3. Vérifier l'ancien mot de passe
        if (!passwordEncoder.matches(
                request.getCurrentPassword(),
                user.getPassword())) {

            throw new RuntimeException("Votre ancien mot de passe est incorrect.");
        }

        // 4. Vérifier la longueur minimale du nouveau mot de passe
        if (request.getNewPassword().length() < 8) {
            throw new RuntimeException(
                    "Le nouveau mot de passe doit contenir au moins 8 caractères.");
        }

        // 5. Vérifier la confirmation du nouveau mot de passe
        if (!request.getNewPassword().equals(request.getConfirmNewPassword())) {
            throw new RuntimeException(
                    "Les nouveaux mots de passe ne correspondent pas.");
        }

        // 6. Hacher le nouveau mot de passe
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));

        // 7. Enregistrer le nouveau mot de passe dans MySQL
        userRepository.save(user);
    }

}
