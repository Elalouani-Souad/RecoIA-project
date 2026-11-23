package com.recoia.activity.service;

import com.recoia.activity.entity.RecommendationFeedback;
import com.recoia.activity.entity.RecommendationFeedback.FeedbackStatus;
import com.recoia.activity.repository.RecommendationFeedbackRepository;

import org.springframework.stereotype.Service;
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
    public RecommendationFeedback addFeedback(
            Long userId, Long formationId, FeedbackStatus status) {

        RecommendationFeedback feedback =
                new RecommendationFeedback(userId, formationId, status);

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
}