package com.recoia.catalog.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "import_batches")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ImportBatch {

    // Identifiant unique de l'import
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Nom du fichier importé
    @Column(nullable = false)
    private String fileName;

    // Date et heure de l'import
    private LocalDateTime importedAt;

    // Nombre de formations importées avec succès
    private Integer importedCount;

    // Nombre de formations rejetées
    private Integer rejectedCount;

    @PrePersist
    protected void onCreate() {
        importedAt = LocalDateTime.now();

        if (importedCount == null) {
            importedCount = 0;
        }

        if (rejectedCount == null) {
            rejectedCount = 0;
        }
    }
}

// RecoIA doit permettre à l'administrateur d'importer plusieurs formations à partir d'un fichier CSV.