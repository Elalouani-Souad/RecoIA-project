package com.recoia.activity.client;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class UserClient {

    private final RestClient restClient;

   public UserClient(
        @LoadBalanced RestClient.Builder builder) {

        this.restClient = builder
                .baseUrl("http://user-service")
                .build();
    }

    // Récupérer le userId depuis User Service
    public Long getCurrentUserId(String token) {

        return restClient.get()
                .uri("/api/users/me/id")
                .header(HttpHeaders.AUTHORIZATION, token)
                .retrieve()
                .body(Long.class);
    }
}
// son role: communique avec User Service pour récupérer l'identifiant réel de l'utilisateur connecté.