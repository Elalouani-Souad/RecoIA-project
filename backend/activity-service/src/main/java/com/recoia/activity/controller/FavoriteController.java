
package com.recoia.activity.controller;

import com.recoia.activity.client.UserClient;
import com.recoia.activity.entity.Favorite;
import com.recoia.activity.service.FavoriteService;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/activity/favorites")
public class FavoriteController {

    private final FavoriteService favoriteService;
    private final UserClient userClient;

    public FavoriteController(
            FavoriteService favoriteService,
            UserClient userClient) {
        this.favoriteService = favoriteService;
        this.userClient = userClient;
    }

    // Vérifier que l'utilisateur connecté est propriétaire des données
    private void verifyOwnership(Long userId, String token) {

        Long currentUserId = userClient.getCurrentUserId(token);

        if (!currentUserId.equals(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Accès interdit : vous ne pouvez consulter que vos propres données."
            );
        }
    }

    // Récupérer les favoris d'un étudiant
    @GetMapping("/{userId}")
    public List<Favorite> getFavorites(
            @PathVariable Long userId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String token) {

        verifyOwnership(userId, token);

        return favoriteService.getFavorites(userId);
    }

    // Ajouter une formation aux favoris
    @PostMapping("/{userId}/{formationId}")
    public Favorite addFavorite(
            @PathVariable Long userId,
            @PathVariable Long formationId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String token) {

        verifyOwnership(userId, token);

        return favoriteService.addFavorite(userId, formationId);
    }

    // Supprimer une formation des favoris
    @DeleteMapping("/{userId}/{formationId}")
    public void removeFavorite(
            @PathVariable Long userId,
            @PathVariable Long formationId,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String token) {

        verifyOwnership(userId, token);

        favoriteService.removeFavorite(userId, formationId);
    }
}
