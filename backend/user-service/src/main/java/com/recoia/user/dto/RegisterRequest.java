package com.recoia.user.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequest {

    private String username;

    private String email;

    private String password;

    private String confirmPassword;
}
// Ce DTO représentera les informations envoyées par Angular lorsqu'un étudiant crée son compte