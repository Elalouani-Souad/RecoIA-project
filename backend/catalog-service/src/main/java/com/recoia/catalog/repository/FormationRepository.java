package com.recoia.catalog.repository;

import com.recoia.catalog.entity.Formation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FormationRepository extends JpaRepository<Formation, Long> {

    List<Formation> findByCategoryId(Long categoryId);

    @Query("""
        SELECT f FROM Formation f
        WHERE (:keyword IS NULL OR LOWER(f.title) LIKE LOWER(CONCAT('%', :keyword, '%')))
        AND (:categoryId IS NULL OR f.category.id = :categoryId)
        AND (:level IS NULL OR LOWER(f.level) = LOWER(:level))
    """)
    List<Formation> searchFormations(
            @Param("keyword") String keyword,
            @Param("categoryId") Long categoryId,
            @Param("level") String level
    );

    boolean existsByTitleIgnoreCaseAndCategoryId(
            String title,
            Long categoryId);
}


// Ce Repository permet de gérer les formations dans notre catalogue.