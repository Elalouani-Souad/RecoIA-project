package com.recoia.catalog.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import java.util.Set;

@Service
public class FileStorageService {

    @Value("${file.upload-dir}")
    private String uploadDir;

    private static final Set<String> ALLOWED_EXTENSIONS =
        Set.of(".jpg", ".jpeg", ".png", ".webp");

    public String storeFile(MultipartFile file) throws IOException {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Veuillez sélectionner une image.");
        }

        if (file.getSize() > 5 * 1024 * 1024) {
            throw new IllegalArgumentException("L'image ne doit pas dépasser 5 Mo.");
        }

        String extension = getFileExtension(file.getOriginalFilename())
                .toLowerCase();

        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException(
                    "Format non autorisé. Utilisez JPG, JPEG, PNG ou WEBP."
            );
        }

        // Créer le dossier s'il n'existe pas
        Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();

        Files.createDirectories(uploadPath);

        // Générer un nom unique pour éviter les conflits
        String fileName = UUID.randomUUID() + extension;

        // Construire le chemin du fichier
        Path targetLocation = uploadPath.resolve(fileName);

        // Enregistrer le fichier
        Files.copy(file.getInputStream(), targetLocation);

        // Retourner le chemin à enregistrer dans MySQL
        return "/uploads/" + fileName;
    }

    private String getFileExtension(String originalFilename) {

        if (originalFilename == null || !originalFilename.contains(".")) {
            return "";
        }

        return originalFilename.substring(
                originalFilename.lastIndexOf(".")
        );
    }
}

