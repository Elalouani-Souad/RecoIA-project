package com.recoia.recommendation.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StudentInterest {

    private Long id;
    private Long studentId;
    private Long categoryId;
}