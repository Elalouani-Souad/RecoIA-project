package com.recoia.user.dto;

import lombok.Builder;
import lombok.Getter;

// DTO utilisé pour retourner un intérêt au frontend
@Getter
@Builder
public class InterestResponse {

    private Long id;
    private Long studentId;
    private Long categoryId;
}
