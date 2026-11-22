
package com.recoia.catalog.service;

import com.recoia.catalog.dto.ImportResponse;
import com.recoia.catalog.entity.ImportBatch;
import com.recoia.catalog.repository.ImportBatchRepository;
import com.recoia.catalog.repository.CategoryRepository;
import com.recoia.catalog.repository.FormationRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.stream.Collectors;

// import java.io.IOException;
// import java.util.Locale;
import java.util.Set;
// import java.util.stream.Collectors;

import com.recoia.catalog.entity.Category;
import com.recoia.catalog.entity.Formation;
// import org.apache.commons.csv.CSVRecord;

@Service
@RequiredArgsConstructor
public class ImportService {

    private final ImportBatchRepository importBatchRepository;
    private final CategoryRepository categoryRepository;
    private final FormationRepository formationRepository;


    // Vérifier le fichier CSV avant son importation (vérifie uniquement la structure générale du fichier)
    public void validateCsvFile(MultipartFile file) throws IOException {

        // Vérifier que le fichier existe et n'est pas vide
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                "Le fichier CSV est vide ou absent."
            );
        }

        // Vérifier l'extension du fichier
        String fileName = file.getOriginalFilename();

        if (fileName == null ||
                !fileName.toLowerCase(Locale.ROOT).endsWith(".csv")) {
            throw new IllegalArgumentException(
                "Veuillez fournir un fichier CSV."
            );
        }

        // Définir les colonnes obligatoires
        Set<String> requiredHeaders = Set.of(
            "title",
            "level",
            "durationhours",
            "categoryname"
        );

        // Lire les en-têtes du fichier CSV
        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setIgnoreHeaderCase(true)
                .setTrim(true)
                .get();

        try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(
                        file.getInputStream(),
                        StandardCharsets.UTF_8
                    ));
             CSVParser parser = format.parse(reader)) {

            // Récupérer les noms des colonnes
            Set<String> headers = parser.getHeaderMap()
                    .keySet()
                    .stream()
                    .map(header -> header.trim().toLowerCase(Locale.ROOT))
                    .collect(Collectors.toSet());

            // Vérifier les colonnes manquantes
            if (!headers.containsAll(requiredHeaders)) {
                Set<String> missingHeaders = requiredHeaders.stream()
                        .filter(header -> !headers.contains(header))
                        .collect(Collectors.toSet());

                throw new IllegalArgumentException(
                    "Colonnes manquantes dans le fichier CSV : "
                    + missingHeaders
                );
            }
        }
    }

    // Importer les formations depuis un fichier CSV
    public ImportResponse importCsv(MultipartFile file) throws IOException {

        // Vérifier le fichier avant de commencer
        validateCsvFile(file);

        int importedCount = 0;
        int rejectedCount = 0;

        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setIgnoreHeaderCase(true)
                .setTrim(true)
                .get();

        try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(
                        file.getInputStream(),
                        StandardCharsets.UTF_8
                    ));
            CSVParser parser = format.parse(reader)) {

            for (CSVRecord record : parser) {

                try {
                    // Récupérer les informations de la ligne
                    String title = record.get("title").trim();
                    String level = record.get("level").trim();
                    String categoryName = record.get("categoryName").trim();

                    String description = record.isMapped("description")
                            ? record.get("description").trim()
                            : null;

                    int durationHours = Integer.parseInt(
                            record.get("durationHours").trim()
                    );

                    // Vérifier les données obligatoires
                    if (title.isEmpty()
                            || level.isEmpty()
                            || categoryName.isEmpty()
                            || durationHours <= 0) {

                        throw new IllegalArgumentException(
                                "Données obligatoires invalides."
                        );
                    }

                    // Rechercher la catégorie
                    Category category = categoryRepository
                            .findByNameIgnoreCase(categoryName)
                            .orElseGet(() -> categoryRepository.save(
                                    Category.builder()
                                            .name(categoryName)
                                            .build()
                            ));

                    // Créer la formation
                    Formation formation = Formation.builder()
                            .title(title)
                            .description(description)
                            .level(level)
                            .durationHours(durationHours)
                            .category(category)
                            .build();

                    formationRepository.save(formation);

                    importedCount++;

                } catch (IllegalArgumentException e) {

                    // Rejeter cette ligne et continuer
                    rejectedCount++;
                }
            }
        }

        // Enregistrer le bilan de l'importation
        ImportBatch batch = ImportBatch.builder()
                .fileName(file.getOriginalFilename())
                .importedCount(importedCount)
                .rejectedCount(rejectedCount)
                .build();

        ImportBatch savedBatch = importBatchRepository.save(batch);

        // Retourner le résultat
        return ImportResponse.builder()
                .id(savedBatch.getId())
                .fileName(savedBatch.getFileName())
                .importedAt(savedBatch.getImportedAt())
                .importedCount(savedBatch.getImportedCount())
                .rejectedCount(savedBatch.getRejectedCount())
                .build();
    }

    // Consulter l'historique des importations CSV
    public java.util.List<ImportResponse> getImportHistory() {

        return importBatchRepository.findAll()
                .stream()
                .map(batch -> ImportResponse.builder()
                        .id(batch.getId())
                        .fileName(batch.getFileName())
                        .importedAt(batch.getImportedAt())
                        .importedCount(batch.getImportedCount())
                        .rejectedCount(batch.getRejectedCount())
                        .build())
                .toList();
    }

}
