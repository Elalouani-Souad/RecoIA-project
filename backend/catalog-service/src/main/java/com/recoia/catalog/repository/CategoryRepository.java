package com.recoia.catalog.repository;

import com.recoia.catalog.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {
  // Vérifier si une catégorie existe déjà avec ce nom
    boolean existsByName(String name);

    // rechercher une catégorie par son nom sans tenir compte des majuscules et minuscules.
    Optional<Category> findByNameIgnoreCase(String name);

}

// permet de communiquer avec la base de données.