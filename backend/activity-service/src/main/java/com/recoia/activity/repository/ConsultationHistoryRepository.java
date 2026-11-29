package com.recoia.activity.repository;

import org.springframework.data.domain.Pageable;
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

    // Compter le nombre total de consultations de tous les étudiants
    @Query("SELECT COUNT(c) FROM ConsultationHistory c")
    long countAllConsultations();

    // Récupérer les 5 formations les plus consultées
    @Query("SELECT c.formationId, COUNT(c) AS total " +
                    "FROM ConsultationHistory c " +
                    "GROUP BY c.formationId " +
                    "ORDER BY total DESC")
    List<Object[]> findMostConsultedFormations(Pageable pageable);
}