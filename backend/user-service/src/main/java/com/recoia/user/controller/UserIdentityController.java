
package com.recoia.user.controller;

import com.recoia.user.entity.User;
import com.recoia.user.repository.UserRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users/me")
public class UserIdentityController {

    private final UserRepository userRepository;

    public UserIdentityController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Récupérer l'identifiant de l'utilisateur connecté
    @GetMapping("/id")
    public ResponseEntity<Long> getCurrentUserId(
            Authentication authentication) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("Utilisateur introuvable"));

        return ResponseEntity.ok(user.getId());
    }
}
