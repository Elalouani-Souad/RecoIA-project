
package com.recoia.recommendation.client;

import java.util.List;
import java.util.Map;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class ActivityClient { // centralise les appels vers Activity Service.

    private final RestClient restClient;

    public ActivityClient(@LoadBalanced RestClient.Builder builder) {
        this.restClient = builder
                .baseUrl("http://activity-service")
                .build();
    }

    public List<Map<String, Object>> getFavorites(Long userId, String token) {

        return restClient.get()
                .uri("/api/activity/favorites/{userId}", userId)
                .header(HttpHeaders.AUTHORIZATION, token)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    public List<Map<String, Object>> getHistory(Long userId, String token) {

        return restClient.get()
                .uri("/api/activity/history/{userId}", userId)
                .header(HttpHeaders.AUTHORIZATION, token)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    public List<Map<String, Object>> getFeedbacks(Long userId, String token) {

        return restClient.get()
                .uri("/api/activity/feedback/{userId}", userId)
                .header(HttpHeaders.AUTHORIZATION, token)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }
}
// Le token JWT est transmis pour vérifier que l'étudiant consulte uniquement sa propre activité.