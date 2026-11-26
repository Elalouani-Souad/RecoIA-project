package com.recoia.activity.repository;
import com.recoia.activity.entity.Rating;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface RatingRepository extends JpaRepository<Rating, Long> {

    Optional<Rating> findByUserIdAndFormationId(
            Long userId,
            Long formationId
    );

    List<Rating> findByFormationId(Long formationId);

    List<Rating> findByUserId(Long userId);
}
