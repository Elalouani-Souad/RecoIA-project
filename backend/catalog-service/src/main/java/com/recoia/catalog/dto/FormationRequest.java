package com.recoia.catalog.dto;

import lombok.*;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FormationRequest {

    @NotBlank(message = "Le titre est obligatoire.")
    @Size(max = 150, message = "Le titre ne doit pas dépasser 150 caractères.")
    private String title;

    @Size(max = 5000, message = "La description ne doit pas dépasser 5000 caractères.")
    private String description;

    private String imageUrl;

    @NotBlank(message = "Le niveau est obligatoire.")
    private String level;

    @NotNull(message = "La durée est obligatoire.")
    @Min(value = 1, message = "La durée doit être supérieure à zéro.")
    private Integer durationHours;

    @NotNull(message = "La catégorie est obligatoire.")
    @Min(value = 1, message = "L'identifiant de la catégorie doit être positif.")
    private Long categoryId;
}
