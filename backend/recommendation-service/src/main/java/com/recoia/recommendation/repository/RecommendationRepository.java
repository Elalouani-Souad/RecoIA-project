package com.recoia.recommendation.repository;

import com.recoia.recommendation.entity.Recommendation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RecommendationRepository
        extends JpaRepository<Recommendation, Long> {

          // Récupérer les recommandations d'un étudiant
          List<Recommendation> findByUserId(Long userId);

          // Récupérer les recommandations d'une génération précise
          List<Recommendation> findByBatchId(Long batchId);

          // Ancienne méthode : nous la supprimerons après adaptation du service
          void deleteByUserId(Long userId);
}
