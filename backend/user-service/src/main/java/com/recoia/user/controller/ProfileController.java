package com.recoia.user.controller;

import com.recoia.user.dto.ProfileRequest;
import com.recoia.user.dto.ProfileResponse;
import com.recoia.user.entity.User;
import com.recoia.user.repository.UserRepository;
import com.recoia.user.service.ProfileService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users/profile")
public class ProfileController {

    private final ProfileService profileService;
    private final UserRepository userRepository;

    public ProfileController(
            ProfileService profileService,
            UserRepository userRepository) {
        this.profileService = profileService;
        this.userRepository = userRepository;
    }

    // Vérifier que l'utilisateur connecté est propriétaire du profil
    private boolean isOwner(Long userId, Authentication authentication) {

        User currentUser = userRepository.findByEmail(authentication.getName())
                .orElse(null);

        return currentUser != null && currentUser.getId().equals(userId);
    }

    // Modifier le profil d'un étudiant
    @PutMapping("/{userId}")
    public ResponseEntity<ProfileResponse> updateProfile(
            @PathVariable Long userId,
            @RequestBody ProfileRequest request,
            Authentication authentication) {

        // Vérifier que l'étudiant modifie son propre profil
        if (!isOwner(userId, authentication)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        ProfileResponse profile = profileService.updateProfile(userId, request);

        return ResponseEntity.ok(profile);
    }

    // Consulter le profil d'un étudiant
    @GetMapping("/{userId}")
    public ResponseEntity<ProfileResponse> getProfile(
            @PathVariable Long userId,
            Authentication authentication) {

        // Vérifier que l'étudiant consulte son propre profil
        if (!isOwner(userId, authentication)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        ProfileResponse profile = profileService.getProfile(userId);

        return ResponseEntity.ok(profile);
    }
}
