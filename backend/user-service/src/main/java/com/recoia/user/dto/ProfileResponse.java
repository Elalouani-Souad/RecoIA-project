package com.recoia.user.dto;

import lombok.Builder;
import lombok.Getter;

// DTO utilisé pour envoyer les informations du profil au frontend
@Getter
@Builder
public class ProfileResponse {

    private Long id;
    private Long userId;
    private String educationLevel;
    private String fieldOfStudy;
}
// ProfileResponse : les données que le backend renvoie au frontend après la modification.