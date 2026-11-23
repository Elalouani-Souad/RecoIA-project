package com.recoia.recommendation.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StudentProfile {

    private Long id;
    private Long userId;
    private String educationLevel;
    private String fieldOfStudy;
}