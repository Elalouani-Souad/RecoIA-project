package com.recoia.catalog.service;

import com.recoia.catalog.dto.FormationRequest;
import com.recoia.catalog.dto.FormationResponse;
import com.recoia.catalog.entity.Category;
import com.recoia.catalog.entity.Formation;
import com.recoia.catalog.repository.CategoryRepository;
import com.recoia.catalog.repository.FormationRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FormationService {

    private final FormationRepository formationRepository;
    private final CategoryRepository categoryRepository;

    // Ajouter une formation
    public FormationResponse createFormation(FormationRequest request) {

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new RuntimeException(
                    "Catégorie introuvable."
                ));

        Formation formation = Formation.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .imageUrl(request.getImageUrl())
                .level(request.getLevel())
                .durationHours(request.getDurationHours())
                .category(category)
                .build();

        Formation savedFormation = formationRepository.save(formation);

        return mapToResponse(savedFormation);
    }

    // Récupérer toutes les formations
    public List<FormationResponse> getAllFormations() {

        return formationRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Rechercher une formation par son ID
    public FormationResponse getFormationById(Long id) {

        Formation formation = formationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                    "Formation introuvable."
                ));

        return mapToResponse(formation);
    }

    // Récupérer les formations d'une catégorie
    public List<FormationResponse> getFormationsByCategory(Long categoryId) {

        if (!categoryRepository.existsById(categoryId)) {
            throw new RuntimeException("Catégorie introuvable.");
        }

        return formationRepository.findByCategoryId(categoryId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Modifier une formation
    public FormationResponse updateFormation(
            Long id, FormationRequest request) {

        Formation formation = formationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                    "Formation introuvable."
                ));

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new RuntimeException(
                    "Catégorie introuvable."
                ));

        formation.setTitle(request.getTitle());
        formation.setDescription(request.getDescription());
        formation.setImageUrl(request.getImageUrl());
        formation.setLevel(request.getLevel());
        formation.setDurationHours(request.getDurationHours());
        formation.setCategory(category);

        Formation updatedFormation = formationRepository.save(formation);

        return mapToResponse(updatedFormation);
    }

    // Supprimer une formation
    public void deleteFormation(Long id) {

        if (!formationRepository.existsById(id)) {
            throw new RuntimeException("Formation introuvable.");
        }

        formationRepository.deleteById(id);
    }

    // Transformer une Entity en DTO Response
    private FormationResponse mapToResponse(Formation formation) {

        return FormationResponse.builder()
                .id(formation.getId())
                .title(formation.getTitle())
                .description(formation.getDescription())
                .imageUrl(formation.getImageUrl())
                .level(formation.getLevel())
                .durationHours(formation.getDurationHours())
                .categoryId(formation.getCategory().getId())
                .categoryName(formation.getCategory().getName())
                .createdAt(formation.getCreatedAt())
                .build();
    }

    public List<FormationResponse> searchFormations(
            String keyword,
            Long categoryId,
            String level) {

        // Transformer les chaînes vides en null
        if (keyword != null && keyword.isBlank()) {
            keyword = null;
        }

        if (level != null && level.isBlank()) {
            level = null;
        }

        // Rechercher les formations selon les critères fournis
        return formationRepository.searchFormations(
                keyword,
                categoryId,
                level
        ).stream()
        .map(this::mapToResponse)
        .toList();
    }

}
