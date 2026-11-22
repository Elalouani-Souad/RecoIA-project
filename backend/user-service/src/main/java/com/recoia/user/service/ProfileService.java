package com.recoia.user.service;

import com.recoia.user.dto.ProfileRequest;
import com.recoia.user.dto.ProfileResponse;
import com.recoia.user.entity.StudentProfile;
import com.recoia.user.entity.User;
import com.recoia.user.repository.StudentProfileRepository;
import com.recoia.user.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class ProfileService {

    private final StudentProfileRepository profileRepository;
    private final UserRepository userRepository;

    public ProfileService(StudentProfileRepository profileRepository,
                          UserRepository userRepository) {
        this.profileRepository = profileRepository;
        this.userRepository = userRepository;
    }

    // Met à jour le profil d'un étudiant et retourne uniquement les données nécessaires
    public ProfileResponse updateProfile(Long userId, ProfileRequest request) {

        // Vérifier que l'utilisateur existe
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable."));

        // Récupérer le profil existant ou en créer un nouveau
        StudentProfile profile = profileRepository.findByUserId(userId)
                .orElseGet(() -> StudentProfile.builder().user(user).build());

        // Mettre à jour les informations du profil
        profile.setEducationLevel(request.getEducationLevel());
        profile.setFieldOfStudy(request.getFieldOfStudy());

        // Enregistrer le profil dans la base de données
        StudentProfile savedProfile = profileRepository.save(profile);

        // Construire la réponse sans exposer directement l'entité User
        return ProfileResponse.builder()
                .id(savedProfile.getId())
                .userId(user.getId())
                .educationLevel(savedProfile.getEducationLevel())
                .fieldOfStudy(savedProfile.getFieldOfStudy())
                .build();
    }


    // Récupérer le profil d'un étudiant
    public ProfileResponse getProfile(Long userId) {

        // Vérifier que l'utilisateur existe
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable."));

        // Rechercher le profil associé à cet utilisateur
        StudentProfile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Profil introuvable."));

        // Construire la réponse sans exposer directement l'entité User
        return ProfileResponse.builder()
                .id(profile.getId())
                .userId(user.getId())
                .educationLevel(profile.getEducationLevel())
                .fieldOfStudy(profile.getFieldOfStudy())
                .build();
    }

}
