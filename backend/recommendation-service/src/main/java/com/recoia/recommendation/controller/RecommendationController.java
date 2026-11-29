package com.recoia.recommendation.controller;

import com.recoia.recommendation.dto.RecommendationResponse;
import com.recoia.recommendation.service.RecommendationService;
import com.recoia.recommendation.dto.RecommendationBatchResponse;
import com.recoia.recommendation.dto.MostRecommendedFormationResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
public class RecommendationController {

    private final RecommendationService recommendationService;

    public RecommendationController(
            RecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    @PostMapping("/generate")
    public ResponseEntity<List<RecommendationResponse>> generateRecommendations(
            @RequestHeader("Authorization") String token) throws Exception {

        List<RecommendationResponse> recommendations =
                recommendationService.generateRecommendations(token);

        return ResponseEntity.ok(recommendations);
    }

    @GetMapping
    public ResponseEntity<List<RecommendationResponse>> getRecommendations(
            @RequestHeader("Authorization") String token) {

        List<RecommendationResponse> recommendations =
                recommendationService.getRecommendations(token);

        return ResponseEntity.ok(recommendations);
    }

    @GetMapping("/history")
    public ResponseEntity<List<RecommendationBatchResponse>> getRecommendationHistory(
            @RequestHeader("Authorization") String token) {

        List<RecommendationBatchResponse> history =
                recommendationService.getRecommendationHistory(token);

        return ResponseEntity.ok(history);
    }

    @GetMapping("/history/{batchId}")
    public ResponseEntity<List<RecommendationResponse>> getRecommendationsByBatch(
            @PathVariable Long batchId,
            @RequestHeader("Authorization") String token) {

        List<RecommendationResponse> recommendations =
                recommendationService.getRecommendationsByBatch(batchId, token);

        return ResponseEntity.ok(recommendations);
    }

    // Récupérer les 5 formations les plus recommandées (ADMIN)
    @GetMapping("/admin/most-recommended")
    public ResponseEntity<List<MostRecommendedFormationResponse>> getMostRecommendedFormations() {

            List<MostRecommendedFormationResponse> formations = recommendationService.getMostRecommendedFormations();

            return ResponseEntity.ok(formations);
    }
}
