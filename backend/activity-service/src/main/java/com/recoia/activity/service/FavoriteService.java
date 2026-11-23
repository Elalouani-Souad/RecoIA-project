package com.recoia.activity.service;

import com.recoia.activity.entity.Favorite;
import com.recoia.activity.repository.FavoriteRepository;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;

    public FavoriteService(FavoriteRepository favoriteRepository) {
        this.favoriteRepository = favoriteRepository;
    }

    // Récupérer les favoris d'un étudiant
    public List<Favorite> getFavorites(Long userId) {
        return favoriteRepository.findByUserId(userId);
    }

    // Ajouter une formation aux favoris
    public Favorite addFavorite(Long userId, Long formationId) {

        // Vérifier si la formation est déjà dans les favoris
        if (favoriteRepository.existsByUserIdAndFormationId(
                userId, formationId)) {

            throw new RuntimeException(
                    "Cette formation est déjà dans vos favoris.");
        }

        Favorite favorite = new Favorite(userId, formationId);

        return favoriteRepository.save(favorite);
    }

    // Supprimer une formation des favoris
    public void removeFavorite(Long userId, Long formationId) {

        Favorite favorite = favoriteRepository
                .findByUserIdAndFormationId(userId, formationId)
                .orElseThrow(() -> new RuntimeException(
                        "Cette formation n'existe pas dans vos favoris."));

        favoriteRepository.delete(favorite);
    }
}