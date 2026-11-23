package com.recoia.catalog.controller;

import java.util.List;

import lombok.RequiredArgsConstructor;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import com.recoia.catalog.dto.FormationResponse;
import com.recoia.catalog.service.FormationService;

@Controller
@RequiredArgsConstructor
public class FormationGraphQLController {

    private final FormationService formationService;

    // Récupérer toutes les formations
    @QueryMapping
    public List<FormationResponse> formations() {
        return formationService.getAllFormations();
    }

    // Récupérer une formation par son ID
    @QueryMapping
    public FormationResponse formationById(@Argument Long id) {
        return formationService.getFormationById(id);
    }

    // Récupérer les formations d'une catégorie
    @QueryMapping
    public List<FormationResponse> formationsByCategory(
            @Argument Long categoryId) {

        return formationService.getFormationsByCategory(categoryId);
    }
}
