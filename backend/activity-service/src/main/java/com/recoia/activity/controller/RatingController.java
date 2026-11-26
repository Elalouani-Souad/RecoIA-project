package com.recoia.activity.controller;
import com.recoia.activity.client.UserClient;
import com.recoia.activity.entity.Rating;
import com.recoia.activity.service.RatingService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/api/activity/ratings")
public class RatingController {

    private final RatingService ratingService;
    private final UserClient userClient;

    public RatingController(
            RatingService ratingService,
            UserClient userClient) {

        this.ratingService = ratingService;
        this.userClient = userClient;
    }

    // Vérifier que l'utilisateur connecté est propriétaire des données
    private void verifyOwnership(Long userId, String token) {

        Long currentUserId = userClient.getCurrentUserId(token);

        if (!currentUserId.equals(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Accès interdit : vous ne pouvez consulter que vos propres données."
            );
        }
    }

    // Récupérer les notes d'une formation
    @GetMapping("/formation/{userId}/{formationId}")
    public ResponseEntity<List<Rating>> getRatingsByFormation(
            @PathVariable Long userId,
            @PathVariable Long formationId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String token) {

        verifyOwnership(userId, token);

        return ResponseEntity.ok(
                ratingService.getRatingsByFormation(formationId)
        );
    }

    // Récupérer les notes d'un étudiant
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Rating>> getRatingsByUser(
            @PathVariable Long userId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String token) {

        verifyOwnership(userId, token);

        return ResponseEntity.ok(
                ratingService.getRatingsByUser(userId)
        );
    }

    // Ajouter ou modifier une note
    @PostMapping("/{userId}/{formationId}")
    public ResponseEntity<Rating> addOrUpdateRating(
            @PathVariable Long userId,
            @PathVariable Long formationId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String token,
            @RequestBody Map<String, Integer> request) {

        verifyOwnership(userId, token);

        Integer score = request.get("score");

        Rating rating = ratingService.addOrUpdateRating(
                userId, formationId, score
        );

        return ResponseEntity.ok(rating);
    }
}