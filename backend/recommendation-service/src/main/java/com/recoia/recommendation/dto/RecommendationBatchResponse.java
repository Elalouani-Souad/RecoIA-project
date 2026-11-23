
package com.recoia.recommendation.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecommendationBatchResponse {

    private Long id;

    private LocalDateTime createdAt;

    private Integer recommendationCount;
}
