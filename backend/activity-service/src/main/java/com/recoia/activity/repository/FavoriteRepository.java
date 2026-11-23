package com.recoia.activity.repository;

import com.recoia.activity.entity.Favorite;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {

    // Récupérer tous les favoris d'un étudiant
    List<Favorite> findByUserId(Long userId);

    // Vérifier si une formation est déjà dans les favoris
    boolean existsByUserIdAndFormationId(Long userId, Long formationId);

    // Rechercher un favori précis
    Optional<Favorite> findByUserIdAndFormationId(Long userId, Long formationId);
}