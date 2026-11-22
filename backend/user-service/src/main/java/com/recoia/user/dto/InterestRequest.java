package com.recoia.user.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class InterestRequest {

    private List<Long> categoryIds;
}
// permettra à Angular d'envoyer les identifiants des catégories sélectionnées au backend.