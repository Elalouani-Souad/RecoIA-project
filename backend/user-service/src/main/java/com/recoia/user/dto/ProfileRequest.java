package com.recoia.user.dto;

import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class ProfileRequest {

    private String educationLevel;

    private String fieldOfStudy;
}
// Ce DTO permettra à Angular d'envoyer les informations du profil étudiant au backend, notamment lorsque l'étudiant complète ou modifie son profil.
// ProfileRequest : les données que le frontend envoie au backend pour modifier le profil.

