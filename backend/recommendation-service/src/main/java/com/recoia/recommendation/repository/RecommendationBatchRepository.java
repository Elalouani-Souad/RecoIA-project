package com.recoia.recommendation.repository;

import com.recoia.recommendation.entity.RecommendationBatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RecommendationBatchRepository
        extends JpaRepository<RecommendationBatch, Long> {

    // Récupérer toutes les générations d'un étudiant
    List<RecommendationBatch> findByUserIdOrderByCreatedAtDesc(Long userId);

    // Récupérer uniquement sa dernière génération
    Optional<RecommendationBatch> findTopByUserIdOrderByCreatedAtDesc(Long userId);

    // Vérifier qu'une génération appartient à un étudiant précis
    Optional<RecommendationBatch> findByIdAndUserId(Long id, Long userId);
    // cela garantit qu'un étudiant ne peut pas consulter l'historique d'un autre étudiant
}
