package com.recoia.recommendation.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "recommendations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Recommendation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @ManyToOne(fetch = FetchType.LAZY) //plusieurs recommandations peuvent appartenir à une même génération.
    @JoinColumn(name = "batch_id", nullable = false)
    private RecommendationBatch batch;

    @Column(nullable = false)
    private Long formationId;

    private Double score;

    @Column(columnDefinition = "TEXT")
    private String explanation;  // contient la justification produite par l'IA.

    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
