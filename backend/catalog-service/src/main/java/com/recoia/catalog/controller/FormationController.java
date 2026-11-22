package com.recoia.catalog.controller;

import com.recoia.catalog.dto.FormationRequest;
import com.recoia.catalog.dto.FormationResponse;
import com.recoia.catalog.service.FormationService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/catalog/formations")
@RequiredArgsConstructor
public class FormationController {

    private final FormationService formationService;

    // Récupérer toutes les formations
    @GetMapping
    public ResponseEntity<List<FormationResponse>> getAllFormations() {
        return ResponseEntity.ok(
                formationService.getAllFormations()
        );
    }

    // Récupérer une formation par son ID
    @GetMapping("/{id}")
    public ResponseEntity<FormationResponse> getFormationById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                formationService.getFormationById(id)
        );
    }

    // Récupérer les formations d'une catégorie
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<FormationResponse>> getFormationsByCategory(
            @PathVariable Long categoryId) {

        return ResponseEntity.ok(
                formationService.getFormationsByCategory(categoryId)
        );
    }

    // Créer une formation
    @PostMapping
    public ResponseEntity<FormationResponse> createFormation(
           @Valid @RequestBody FormationRequest request) {  // @Valid pour que Spring déclenche automatiquement les contrôles définis dans FormationRequest

        return ResponseEntity.ok(
                formationService.createFormation(request)
        );
    }

    // Modifier une formation
    @PutMapping("/{id}")
    public ResponseEntity<FormationResponse> updateFormation(
            @PathVariable Long id,
            @Valid @RequestBody FormationRequest request) {

        return ResponseEntity.ok(
                formationService.updateFormation(id, request)
        );
    }

    // Supprimer une formation
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFormation(
            @PathVariable Long id) {

        formationService.deleteFormation(id);

        return ResponseEntity.noContent().build();
    }

    // l'endpoint de recherche
    @GetMapping("/search")
    public ResponseEntity<List<FormationResponse>> searchFormations(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String level) {

        return ResponseEntity.ok(
                formationService.searchFormations(keyword, categoryId, level)
        );
    }

}
