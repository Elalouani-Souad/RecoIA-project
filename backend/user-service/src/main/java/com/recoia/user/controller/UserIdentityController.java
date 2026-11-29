package com.recoia.user.controller;

import java.util.Map;
import com.recoia.user.entity.User;
import com.recoia.user.repository.UserRepository;
import com.recoia.user.service.AuthService;
import com.recoia.user.dto.AuthResponse;
import com.recoia.user.dto.UpdateUserRequest;
import com.recoia.user.dto.ChangePasswordRequest;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/users/me")
public class UserIdentityController {

    private final UserRepository userRepository;
    private final AuthService authService;

    public UserIdentityController(UserRepository userRepository, AuthService authService) {
        this.userRepository = userRepository;
        this.authService = authService;
    }

    // Récupérer l'identifiant de l'utilisateur connecté
    @GetMapping("/id")
    public ResponseEntity<Long> getCurrentUserId(
            Authentication authentication) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("Utilisateur introuvable"));

        return ResponseEntity.ok(user.getId());
    }

    // Modifier les informations personnelles de l'utilisateur connecté
    @PutMapping("/profile")
    public ResponseEntity<AuthResponse> updateProfile(
            @RequestBody UpdateUserRequest request,
            Authentication authentication) {

        AuthResponse response = authService.updateUser(
                authentication.getName(),
                request);

        return ResponseEntity.ok(response);
    }

    // Modifier le mot de passe de l'utilisateur connecté
    @PutMapping("/password")
    public ResponseEntity<Map<String, String>> changePassword(
            @RequestBody ChangePasswordRequest request,
            Authentication authentication) {

        authService.changePassword(
                authentication.getName(),
                request);

        return ResponseEntity.ok(
                Map.of(
                        "message",
                        "Votre mot de passe a été modifié avec succès."));
    }

    // Récupérer le nombre total d'utilisateurs (ADMIN)
    @GetMapping("/admin/count")
    public ResponseEntity<Long> countUsers() {

            long totalUsers = userRepository.count();

            return ResponseEntity.ok(totalUsers);
    }
}
