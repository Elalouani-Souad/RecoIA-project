package com.recoia.catalog.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FormationResponse {

    private Long id;

    private String title;

    private String description;

    private String imageUrl;

    private String level;

    private Integer durationHours;

    private Long categoryId;

    private String categoryName;

    private LocalDateTime createdAt;
}
