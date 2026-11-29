package com.recoia.activity.controller;

import com.recoia.activity.entity.RecommendationFeedback;
import com.recoia.activity.entity.RecommendationFeedback.FeedbackStatus;
import com.recoia.activity.service.RecommendationFeedbackService;
import com.recoia.activity.client.UserClient;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;




@RestController
@RequestMapping("/api/activity/feedback")
public class RecommendationFeedbackController {

    private final RecommendationFeedbackService feedbackService;
    private final UserClient userClient;

    public RecommendationFeedbackController(
            RecommendationFeedbackService feedbackService,
            UserClient userClient) {
        this.feedbackService = feedbackService;
        this.userClient = userClient;
    }

    // Vérifier que l'utilisateur connecté est propriétaire
    private void verifyOwnership(Long userId, String token) {

        Long currentUserId = userClient.getCurrentUserId(token);

        if (!currentUserId.equals(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Vous n'avez pas accès à ces réactions."
            );
        }
    }

    // Récupérer les réactions d'un étudiant
    @GetMapping("/{userId}")
    public List<RecommendationFeedback> getFeedbacks(
            @PathVariable Long userId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String token) {

        verifyOwnership(userId, token);

        return feedbackService.getFeedbacks(userId);
    }

    // Enregistrer une réaction
    @PostMapping("/{userId}/{formationId}")
    public RecommendationFeedback addFeedback(
            @PathVariable Long userId,
            @PathVariable Long formationId,
            @RequestParam FeedbackStatus status,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String token) {

        verifyOwnership(userId, token);

        return feedbackService.addFeedback(userId, formationId, status);
    }

    // Compter les recommandations acceptées
    @GetMapping("/{userId}/accepted/count")
    public long countAccepted(
            @PathVariable Long userId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String token) {

        verifyOwnership(userId, token);

        return feedbackService.countAccepted(userId);
    }

    // Compter les recommandations refusées
    @GetMapping("/{userId}/rejected/count")
    public long countRejected(
            @PathVariable Long userId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String token) {

        verifyOwnership(userId, token);

        return feedbackService.countRejected(userId);
    }

    // Statistiques administrateur : total des recommandations acceptées
    @GetMapping("/admin/accepted/count")
    public long countAllAccepted() {
        return feedbackService.countAllAccepted();
    }

    // Statistiques administrateur : total des recommandations refusées
    @GetMapping("/admin/rejected/count")
    public long countAllRejected() {
        return feedbackService.countAllRejected();
    }
}
