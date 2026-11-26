package com.recoia.activity.entity;
import lombok.Getter;
import lombok.Setter;
import jakarta.persistence.UniqueConstraint;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "recommendation_feedback", uniqueConstraints = {
        @UniqueConstraint(columnNames = { "userId", "formationId" })
})
public class RecommendationFeedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Long formationId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FeedbackStatus status;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    // Enum interne
    public enum FeedbackStatus {
        ACCEPTED,
        REJECTED
    }

    public RecommendationFeedback() {
    }

    public RecommendationFeedback(Long userId, Long formationId, FeedbackStatus status) {
        this.userId = userId;
        this.formationId = formationId;
        this.status = status;
        this.createdAt = LocalDateTime.now();
    }

    // Getters et Setters
}

// Cette entité permet d'enregistrer la réaction d'un étudiant lorsqu'il reçoit une recommandation de formation.