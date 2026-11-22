package com.recoia.catalog.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "formations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Formation {

    // Identifiant unique de la formation
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Titre obligatoire de la formation
    @Column(nullable = false, length = 150)
    private String title;

    // Description de la formation
    @Column(columnDefinition = "TEXT")
    private String description;

    // Chemin ou URL de l'image
    private String imageUrl;

    // Niveau : Débutant, Intermédiaire ou Avancé
    @Column(length = 50)
    private String level;

    // Durée de la formation en heures
    private Integer durationHours;

    // Plusieurs formations peuvent appartenir à une catégorie
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    // Date de création
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
// Une formation représente un cours disponible dans notre catalogue RecoIA.