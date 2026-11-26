package com.recoia.activity.repository;

import com.recoia.activity.entity.ConsultationHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ConsultationHistoryRepository
        extends JpaRepository<ConsultationHistory, Long> {

    // Récupérer l'historique de consultation d'un étudiant
    List<ConsultationHistory> findByUserIdOrderByConsultedAtDesc(Long userId);

    // Récupérer les consultations d'une formation
    List<ConsultationHistory> findByUserIdAndFormationId(
            Long userId, Long formationId);

    // Compter les formations différentes consultées
    @Query("SELECT COUNT(DISTINCT c.formationId) " +
                    "FROM ConsultationHistory c " +
                    "WHERE c.userId = :userId")
    long countDistinctFormationsByUserId(@Param("userId") Long userId);
}