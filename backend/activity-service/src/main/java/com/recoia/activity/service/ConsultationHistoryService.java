package com.recoia.activity.service;

import com.recoia.activity.entity.ConsultationHistory;
import com.recoia.activity.repository.ConsultationHistoryRepository;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ConsultationHistoryService {

    private final ConsultationHistoryRepository historyRepository;

    public ConsultationHistoryService(
            ConsultationHistoryRepository historyRepository) {
        this.historyRepository = historyRepository;
    }

    // Récupérer l'historique d'un étudiant
    public List<ConsultationHistory> getHistory(Long userId) {
        return historyRepository.findByUserIdOrderByConsultedAtDesc(userId);
    }

    // Enregistrer une consultation
    public ConsultationHistory addConsultation(
            Long userId, Long formationId) {

        ConsultationHistory consultation =
                new ConsultationHistory(userId, formationId);

        return historyRepository.save(consultation);
    }

    // Récupérer les consultations d'une formation précise
    public List<ConsultationHistory> getFormationHistory(
            Long userId, Long formationId) {

        return historyRepository.findByUserIdAndFormationId(
                userId, formationId);
    }

    // Compter le nombre de formations différentes consultées
    public long countDistinctFormations(Long userId) {
        return historyRepository.countDistinctFormationsByUserId(userId);
    }

    // Compter le nombre total de consultations de tous les étudiants
    public long countAllConsultations() {
        return historyRepository.countAllConsultations();
    }

    // Récupérer les 5 formations les plus consultées
    public List<Object[]> getMostConsultedFormations() {
        return historyRepository.findMostConsultedFormations(
                PageRequest.of(0, 5));
    }
}
