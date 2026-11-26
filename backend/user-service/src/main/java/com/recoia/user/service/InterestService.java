package com.recoia.user.service;

import com.recoia.user.dto.InterestRequest;
import com.recoia.user.dto.InterestResponse;
import com.recoia.user.entity.StudentInterest;
import com.recoia.user.entity.User;
import com.recoia.user.repository.StudentInterestRepository;
import com.recoia.user.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InterestService {

    private final StudentInterestRepository interestRepository;
    private final UserRepository userRepository;

    public InterestService(StudentInterestRepository interestRepository,
                           UserRepository userRepository) {
        this.interestRepository = interestRepository;
        this.userRepository = userRepository;
    }

    // Mettre à jour les catégories d'intérêt d'un étudiant
    @Transactional
    public List<InterestResponse> updateInterests(Long userId, InterestRequest request) {

        // Vérifier que l'étudiant existe
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable."));

        // Supprimer les anciens intérêts pour les remplacer par les nouveaux
        interestRepository.deleteByStudentId(userId);

        // Exécuter immédiatement la suppression dans la base de données
        interestRepository.flush();

        // Créer les nouveaux intérêts à partir des identifiants des catégories
        List<StudentInterest> interests = request.getCategoryIds()
                .stream()
                .distinct()
                .map(categoryId -> StudentInterest.builder()
                        .student(user)
                        .categoryId(categoryId)
                        .build())
                .toList();

        // Enregistrer les nouveaux intérêts
        List<StudentInterest> savedInterests = interestRepository.saveAll(interests);

        // Transformer les entités en DTO pour ne pas exposer l'objet User
        return savedInterests.stream()
                .map(interest -> InterestResponse.builder()
                        .id(interest.getId())
                        .studentId(user.getId())
                        .categoryId(interest.getCategoryId())
                        .build())
                .toList();
    }

    // Récupérer les catégories d'intérêt d'un étudiant
    public List<InterestResponse> getInterests(Long userId) {

        // Vérifier que l'étudiant existe
        if (!userRepository.existsById(userId)) {
            throw new RuntimeException("Utilisateur introuvable.");
        }

        // Récupérer les intérêts depuis la base de données
        return interestRepository.findByStudentId(userId).stream()
                .map(interest -> InterestResponse.builder()
                        .id(interest.getId())
                        .studentId(userId)
                        .categoryId(interest.getCategoryId())
                        .build())
                .toList();
    }
}
