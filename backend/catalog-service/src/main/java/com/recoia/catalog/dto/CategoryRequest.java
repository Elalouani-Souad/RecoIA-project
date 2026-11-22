package com.recoia.catalog.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryRequest {

    private String name;

    private String description;
}
// ce DTO représente les données reçues par le backend.