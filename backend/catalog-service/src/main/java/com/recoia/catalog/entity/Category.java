package com.recoia.catalog.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "categories")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Category {

    // Identifiant unique de la catégorie
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Nom de la catégorie (obligatoire et unique)
    @Column(nullable = false, unique = true, length = 100)
    private String name;

    // Description de la catégorie
    @Column(length = 500)
    private String description;
}
