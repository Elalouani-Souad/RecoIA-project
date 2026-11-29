package com.recoia.activity.repository;

import com.recoia.activity.entity.RecommendationFeedback;
import com.recoia.activity.entity.RecommendationFeedback.FeedbackStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface RecommendationFeedbackRepository
        extends JpaRepository<RecommendationFeedback, Long> {

    // Récupérer les réactions d'un étudiant
    List<RecommendationFeedback> findByUserId(Long userId);

    // Récupérer les réactions pour une formation précise
    List<RecommendationFeedback> findByFormationId(Long formationId);

    // Rechercher la réaction d'un étudiant pour une formation
    Optional<RecommendationFeedback> findByUserIdAndFormationId(
            Long userId, Long formationId);

    // Compter les recommandations acceptées ou refusées
    long countByUserIdAndStatus(Long userId, FeedbackStatus status);

    // Compter toutes les réactions selon leur statut
    long countByStatus(FeedbackStatus status);
}