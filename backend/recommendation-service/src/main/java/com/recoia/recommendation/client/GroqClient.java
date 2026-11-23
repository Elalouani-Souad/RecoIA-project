
package com.recoia.recommendation.client;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Component
public class GroqClient {

    private final RestClient restClient;

    public GroqClient(
            @Qualifier("groqRestClient") RestClient restClient) {
        this.restClient = restClient; 
    }

    public String generateContent(String prompt) {

        Map<String, Object> request = Map.of(
                "model", "openai/gpt-oss-20b",
                "messages", List.of(
                        Map.of(
                                "role", "user",
                                "content", prompt
                        )
                ),
                "temperature", 0.3
        );

        Map response = restClient.post() //envoie une requête HTTP POST à Groq.
                .body(request)
                .retrieve()
                .body(Map.class);

        List<Map<String, Object>> choices = // récupère les réponses proposées par l'API.
                (List<Map<String, Object>>) response.get("choices");

        Map<String, Object> message =
                (Map<String, Object>) choices.get(0).get("message");

        return (String) message.get("content"); //récupère le texte généré par l'IA.
    }
}

// GroqClient communique avec l'API externe.