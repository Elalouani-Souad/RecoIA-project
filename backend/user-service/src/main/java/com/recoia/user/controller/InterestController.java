package com.recoia.user.controller;

import com.recoia.user.dto.InterestRequest;
import com.recoia.user.dto.InterestResponse;
import com.recoia.user.entity.User;
import com.recoia.user.repository.UserRepository;
import com.recoia.user.service.InterestService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users/interests")
public class InterestController {

    private final InterestService interestService;
    private final UserRepository userRepository;

    public InterestController(
            InterestService interestService,
            UserRepository userRepository) {
        this.interestService = interestService;
        this.userRepository = userRepository;
    }

    // Vérifier que l'utilisateur connecté est propriétaire des intérêts
    private boolean isOwner(Long userId, Authentication authentication) {

        User currentUser = userRepository.findByEmail(authentication.getName())
                .orElse(null);

        return currentUser != null && currentUser.getId().equals(userId);
    }

    // Modifier les catégories d'intérêt d'un étudiant
    @PutMapping("/{userId}")
    public ResponseEntity<List<InterestResponse>> updateInterests(
            @PathVariable Long userId,
            @RequestBody InterestRequest request,
            Authentication authentication) {

        // Vérifier que l'étudiant modifie ses propres intérêts
        if (!isOwner(userId, authentication)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        List<InterestResponse> interests =
                interestService.updateInterests(userId, request);

        return ResponseEntity.ok(interests);
    }

    // Récupérer les catégories d'intérêt d'un étudiant
    @GetMapping("/{userId}")
    public ResponseEntity<List<InterestResponse>> getInterests(
            @PathVariable Long userId,
            Authentication authentication) {

        // Vérifier que l'étudiant consulte ses propres intérêts
        if (!isOwner(userId, authentication)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        List<InterestResponse> interests =
                interestService.getInterests(userId);

        return ResponseEntity.ok(interests);
    }
}
