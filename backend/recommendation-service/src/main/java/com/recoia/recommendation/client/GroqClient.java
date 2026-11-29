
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
                                        Map.of("role", "user", "content", prompt)),
                        "temperature", 0.3,
                        "max_completion_tokens", 4096,
                        "reasoning_effort", "low",
                        "include_reasoning", false,
                        "response_format", Map.of("type", "json_object")
        );

        try {
                Map response = restClient.post()
                                .body(request)
                                .retrieve()
                                .body(Map.class);

                if (response == null) {
                        throw new IllegalStateException(
                                        "Groq a retourné une réponse vide.");
                }

                List<Map<String, Object>> choices = (List<Map<String, Object>>) response.get("choices");

                if (choices == null || choices.isEmpty()) {
                        throw new IllegalStateException(
                                        "Groq n'a retourné aucune réponse exploitable.");
                }

                Map<String, Object> choice = choices.get(0);

                System.out.println("GROQ FINISH REASON = " + choice.get("finish_reason"));

                Map<String, Object> message =
                                (Map<String, Object>) choice.get("message");

                if (message == null || message.get("content") == null) {
                        throw new IllegalStateException(
                                        "Le contenu généré par Groq est vide.");
                }

                String content = message.get("content").toString();

                System.out.println("GROQ CONTENT LENGTH = " + content.length());

                if (content.isBlank()) {
                        throw new IllegalStateException(
                                        "Groq a retourné un contenu vide.");
                }

                return content;

        } catch (org.springframework.web.client.HttpClientErrorException.TooManyRequests e) {

                throw new IllegalStateException(
                                "Le service Groq est temporairement limité (erreur 429). " +
                                                "Veuillez patienter quelques instants avant de réessayer.");

        } catch (org.springframework.web.client.RestClientResponseException e) {

                throw new IllegalStateException(
                                "Erreur lors de la communication avec Groq : HTTP "
                                                + e.getStatusCode().value());
        }
}
}

// GroqClient communique avec l'API externe.