package com.recoia.activity.service;
import com.recoia.activity.entity.Rating;
import com.recoia.activity.repository.RatingRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class RatingService {

    private final RatingRepository ratingRepository;

    public RatingService(RatingRepository ratingRepository) {
        this.ratingRepository = ratingRepository;
    }

    // Récupérer les évaluations d'une formation
    public List<Rating> getRatingsByFormation(Long formationId) {
        return ratingRepository.findByFormationId(formationId);
    }

    // Récupérer les évaluations d'un étudiant
    public List<Rating> getRatingsByUser(Long userId) {
        return ratingRepository.findByUserId(userId);
    }

    // Ajouter ou modifier une note
    public Rating addOrUpdateRating(
            Long userId,
            Long formationId,
            Integer score) {

        // Vérifier que la note est comprise entre 1 et 5
        if (score == null || score < 1 || score > 5) {
            throw new RuntimeException(
                    "La note doit être comprise entre 1 et 5.");
        }

        // Vérifier si l'étudiant a déjà noté cette formation
        Rating rating = ratingRepository
                .findByUserIdAndFormationId(userId, formationId)
                .orElse(null);

        if (rating != null) {

            // Modifier la note existante
            rating.setScore(score);

        } else {

            // Créer une nouvelle évaluation
            rating = new Rating(userId, formationId, score);
        }

        return ratingRepository.save(rating);
    }
}