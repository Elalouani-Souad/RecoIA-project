
package com.recoia.recommendation.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GroqRecommendation {

    private Long formationId;

    private Double score; // indique son degré de pertinence.

    private String explanation; //explique pourquoi elle est recommandée.
}
