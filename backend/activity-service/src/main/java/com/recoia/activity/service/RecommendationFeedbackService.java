package com.recoia.activity.service;

import com.recoia.activity.entity.RecommendationFeedback;
import com.recoia.activity.entity.RecommendationFeedback.FeedbackStatus;
import com.recoia.activity.repository.RecommendationFeedbackRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RecommendationFeedbackService {

    private final RecommendationFeedbackRepository feedbackRepository;

    public RecommendationFeedbackService(
            RecommendationFeedbackRepository feedbackRepository) {
        this.feedbackRepository = feedbackRepository;
    }

    // Récupérer les réactions d'un étudiant
    public List<RecommendationFeedback> getFeedbacks(Long userId) {
        return feedbackRepository.findByUserId(userId);
    }

    // Enregistrer une réaction à une recommandation
    // Enregistrer ou mettre à jour la réaction d'un étudiant
    public RecommendationFeedback addFeedback(
            Long userId, Long formationId, FeedbackStatus status) {

        // Rechercher une réaction existante
        RecommendationFeedback feedback = feedbackRepository
                .findByUserIdAndFormationId(userId, formationId)
                .orElse(new RecommendationFeedback(userId, formationId, status));

        // Mettre à jour le statut
        feedback.setStatus(status);

        // Mettre à jour la date de la dernière réaction
        feedback.setCreatedAt(LocalDateTime.now());

        return feedbackRepository.save(feedback);
    }

    // Compter les recommandations acceptées
    public long countAccepted(Long userId) {
        return feedbackRepository.countByUserIdAndStatus(
                userId, FeedbackStatus.ACCEPTED);
    }

    // Compter les recommandations refusées
    public long countRejected(Long userId) {
        return feedbackRepository.countByUserIdAndStatus(
                userId, FeedbackStatus.REJECTED);
    }

    // Compter toutes les recommandations acceptées
    public long countAllAccepted() {
        return feedbackRepository.countByStatus(FeedbackStatus.ACCEPTED);
    }

    // Compter toutes les recommandations refusées
    public long countAllRejected() {
        return feedbackRepository.countByStatus(FeedbackStatus.REJECTED);
    }
}