package com.recoia.activity.controller;

import com.recoia.activity.entity.ConsultationHistory;
import com.recoia.activity.service.ConsultationHistoryService;
import com.recoia.activity.client.UserClient;
//import com.recoia.activity.entity.ConsultationHistory;
//import com.recoia.activity.service.ConsultationHistoryService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

//import org.springframework.web.bind.annotation.*;
//import java.util.List;


@RestController
@RequestMapping("/api/activity/history")
public class ConsultationHistoryController {

    private final ConsultationHistoryService historyService;
    private final UserClient userClient;

    public ConsultationHistoryController(
            ConsultationHistoryService historyService,
            UserClient userClient) {
        this.historyService = historyService;
        this.userClient = userClient;
    }

    // Vérifier que l'utilisateur connecté est propriétaire de l'historique
    private void verifyOwnership(Long userId, String token) {

        Long currentUserId = userClient.getCurrentUserId(token);

        if (!currentUserId.equals(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Vous n'avez pas accès à cet historique."
            );
        }
    }

    // Récupérer l'historique d'un étudiant
    @GetMapping("/{userId}")
    public List<ConsultationHistory> getHistory(
            @PathVariable Long userId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String token) {

        verifyOwnership(userId, token);

        return historyService.getHistory(userId);
    }

    // Enregistrer une consultation
    @PostMapping("/{userId}/{formationId}")
    public ConsultationHistory addConsultation(
            @PathVariable Long userId,
            @PathVariable Long formationId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String token) {

        verifyOwnership(userId, token);

        return historyService.addConsultation(userId, formationId);
    }

    // Récupérer les consultations d'une formation précise
    @GetMapping("/{userId}/formation/{formationId}")
    public List<ConsultationHistory> getFormationHistory(
            @PathVariable Long userId,
            @PathVariable Long formationId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String token) {

        verifyOwnership(userId, token);

        return historyService.getFormationHistory(userId, formationId);
    }

    // Compter le nombre de formations différentes consultées
    @GetMapping("/{userId}/count")
    public long countDistinctFormations(
            @PathVariable Long userId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String token) {

        verifyOwnership(userId, token);

        return historyService.countDistinctFormations(userId);
    }

    // Statistiques administrateur : nombre total de consultations
    @GetMapping("/admin/consultations/count")
    public long countAllConsultations() {
        return historyService.countAllConsultations();
    }

    // Statistiques administrateur : Top 5 des formations les plus consultées
    @GetMapping("/admin/most-consulted")
    public List<Object[]> getMostConsultedFormations() {
        return historyService.getMostConsultedFormations();
    }
}

// remarque : chaque appel POST crée une nouvelle ligne dans consultation_history, même si l'étudiant a déjà consulté cette formation.