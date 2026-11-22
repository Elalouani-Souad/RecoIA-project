
package com.recoia.catalog.controller;

import com.recoia.catalog.dto.ImportResponse;
import com.recoia.catalog.service.ImportService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

import java.io.IOException;

// un endpoint REST qui permettra d'envoyer un fichier CSV au Catalog Service.
@RestController
@RequestMapping("/api/catalog/import")
@RequiredArgsConstructor
public class ImportController {

    private final ImportService importService;

    // Importer les formations depuis un fichier CSV
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ImportResponse> importCsv(
            @RequestParam("file") MultipartFile file
    ) throws IOException {

        ImportResponse response = importService.importCsv(file);

        return ResponseEntity.ok(response);
    }

    // Consulter l'historique des importations CSV
    @GetMapping("/history")
    public ResponseEntity<List<ImportResponse>> getImportHistory() {

        return ResponseEntity.ok(importService.getImportHistory());
    }
}
