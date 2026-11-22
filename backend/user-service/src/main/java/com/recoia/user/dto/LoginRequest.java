package com.recoia.user.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequest {

    private String email;

    private String password;
}
// utilisé lorsqu'un étudiant souhaite se connecter à son compte RecoIA.