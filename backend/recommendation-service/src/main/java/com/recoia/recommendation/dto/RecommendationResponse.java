
package com.recoia.recommendation.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecommendationResponse {

    private Long id;

    private Long formationId;

    private String formationTitle;

    private String formationDescription;

    private String level;

    private Integer durationHours;

    private String categoryName;

    private Double score; // pertinence calculée.

    private String explanation; //raison pour laquelle l'IA recommande cette formation.

    private LocalDateTime createdAt;
}
