package com.recoia.activity.repository;

import com.recoia.activity.entity.ConsultationHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ConsultationHistoryRepository
        extends JpaRepository<ConsultationHistory, Long> {

    // Récupérer l'historique de consultation d'un étudiant
    List<ConsultationHistory> findByUserId(Long userId);

    // Récupérer l'historique d'une formation
    List<ConsultationHistory> findByUserIdAndFormationId(
            Long userId, Long formationId);
}