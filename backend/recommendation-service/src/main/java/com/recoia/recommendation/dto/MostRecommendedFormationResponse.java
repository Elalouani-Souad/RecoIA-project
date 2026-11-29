package com.recoia.recommendation.dto;

public record MostRecommendedFormationResponse(
        Long formationId,
        String formationTitle,
        long totalRecommendations
) {
}