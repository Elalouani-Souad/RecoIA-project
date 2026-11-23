package com.recoia.recommendation.client;

import com.recoia.recommendation.dto.StudentProfile;
import com.recoia.recommendation.dto.StudentInterest;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class UserClient {

    private final RestClient restClient;

    public UserClient(@LoadBalanced RestClient.Builder builder) {
        this.restClient = builder
                .baseUrl("http://user-service")
                .build();
    }

    public Long getCurrentUserId(String token) {
        return restClient.get()
                .uri("/api/users/me/id")
                .header(HttpHeaders.AUTHORIZATION, token)
                .retrieve()
                .body(Long.class);
    }

    public StudentProfile getStudentProfile(Long userId, String token) {
        return restClient.get()
                .uri("/api/users/profile/{userId}", userId)
                .header(HttpHeaders.AUTHORIZATION, token)
                .retrieve()
                .body(StudentProfile.class);
    }

    public List<StudentInterest> getStudentInterests(Long userId, String token) {
        return restClient.get()
                .uri("/api/users/interests/{userId}", userId)
                .header(HttpHeaders.AUTHORIZATION, token)
                .retrieve()
                .body(new org.springframework.core.ParameterizedTypeReference<List<StudentInterest>>() {});
    }
}
