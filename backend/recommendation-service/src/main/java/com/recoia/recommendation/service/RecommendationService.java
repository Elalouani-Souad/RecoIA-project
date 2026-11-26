package com.recoia.recommendation.service;

import com.recoia.recommendation.client.GroqClient;
import com.recoia.recommendation.client.ActivityClient;
import com.recoia.recommendation.client.CatalogGrpcClient;
import com.recoia.recommendation.client.UserClient;
import com.recoia.recommendation.repository.RecommendationBatchRepository;
import com.recoia.recommendation.repository.RecommendationRepository;

import org.springframework.stereotype.Service;

import com.recoia.catalog.grpc.FormationListResponse;
import com.recoia.catalog.grpc.FormationMessage;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.recoia.recommendation.dto.GroqRecommendation;
import com.recoia.recommendation.dto.RecommendationBatchResponse;

import java.util.List;
import java.util.Map;
import com.recoia.catalog.grpc.FormationMessage;
import com.recoia.recommendation.dto.RecommendationResponse;
import com.recoia.recommendation.dto.StudentInterest;
import com.recoia.recommendation.dto.StudentProfile;
import com.recoia.recommendation.entity.Recommendation;
import com.recoia.recommendation.entity.RecommendationBatch;

import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

@Service
public class RecommendationService {

    private final UserClient userClient;
    private final ActivityClient activityClient;
    private final CatalogGrpcClient catalogGrpcClient;
    private final RecommendationRepository recommendationRepository;
    private final RecommendationBatchRepository batchRepository;
    private final GroqClient groqClient;
    private final ObjectMapper objectMapper;

    public RecommendationService(
            UserClient userClient,
            ActivityClient activityClient,
            CatalogGrpcClient catalogGrpcClient,
            RecommendationRepository recommendationRepository,
            RecommendationBatchRepository batchRepository,
            GroqClient groqClient,
            ObjectMapper objectMapper) {

        this.userClient = userClient; // Récupérer l'identifiant de l'étudiant
        this.activityClient = activityClient; // Récupérer ses favoris, son historique et ses feedbacks
        this.catalogGrpcClient = catalogGrpcClient; // Récupérer les formations disponibles
        this.recommendationRepository = recommendationRepository;
        this.batchRepository = batchRepository;
         this.groqClient = groqClient;
         this.objectMapper = objectMapper;
    }
    
    // fournir à Groq les informations nécessaires pour choisir les formations adaptées à chaque étudiant.
        
    private String buildPrompt(
            StudentProfile profile,
            List<StudentInterest> interests,
            List<Map<String, Object>> favorites,
            List<Map<String, Object>> history,
            List<Map<String, Object>> feedbacks,
            FormationListResponse formations) {

        StringBuilder prompt = new StringBuilder();

        prompt.append("""
                Tu es un système intelligent de recommandation de formations
                destiné aux étudiants.

                Ton objectif est de recommander les formations les plus adaptées
                au profil, aux intérêts et aux activités de l'étudiant.

                Voici le profil de l'étudiant :

                """);

        prompt.append("Niveau d'études : ")
                .append(profile.getEducationLevel()).append("\n");

        prompt.append("Domaine d'études : ")
                .append(profile.getFieldOfStudy()).append("\n");

        prompt.append("Catégories préférées (IDs) : ")
                .append(interests.stream()
                        .map(StudentInterest::getCategoryId)
                        .toList())
                .append("\n\n");

        prompt.append("Favoris : ").append(favorites).append("\n");

        prompt.append("Historique de consultation : ")
                .append(history).append("\n");

        prompt.append("Feedbacks précédents : ")
                .append(feedbacks).append("\n\n");

        prompt.append("Voici les formations disponibles :\n");

        for (FormationMessage formation : formations.getFormationsList()) {

            prompt.append("ID : ").append(formation.getId()).append("\n");
            prompt.append("Titre : ").append(formation.getTitle()).append("\n");
            prompt.append("Description : ")
                    .append(formation.getDescription()).append("\n");
            prompt.append("Niveau : ").append(formation.getLevel()).append("\n");
            prompt.append("Durée : ")
                    .append(formation.getDurationHours()).append(" heures\n");
            prompt.append("Catégorie : ")
                    .append(formation.getCategoryName()).append("\n\n");
        }

        prompt.append("""
                Analyse toutes ces informations et recommande au maximum 5 formations.

                Règles importantes pour personnaliser les recommandations :

                1. FAVORIS :
                Privilégie les formations ajoutées aux favoris par l'étudiant
                pour identifier ses centres d'intérêt.

                2. HISTORIQUE DE CONSULTATION :
                Utilise les formations consultées pour mieux comprendre
                les sujets qui intéressent l'étudiant.

                3. FEEDBACKS :
                - ACCEPTED : l'étudiant a accepté cette recommandation.
                Privilégie les formations similaires dans les prochaines recommandations.
                - REJECTED : l'étudiant a rejeté cette recommandation.
                Évite de recommander à nouveau cette formation.

                4. PROFIL ET INTÉRÊTS :
                Privilégie les formations correspondant au domaine,
                au niveau d'études et aux catégories préférées de l'étudiant.

                5. ÉQUILIBRE :
                Combine toutes les informations disponibles.
                Ne te base pas uniquement sur un seul critère.

                Retourne uniquement un tableau JSON valide, sans Markdown,
                avec cette structure :

                [
                {
                "formationId": 1,
                "score": 0.95,
                "explanation": "Explication de la recommandation"
                }
                ]

                Le score doit être compris entre 0 et 1.
                Utilise uniquement les identifiants des formations disponibles.
                Ne recommande pas une formation inexistante.
                """);


        return prompt.toString();
    }

    @Transactional
    public List<RecommendationResponse> generateRecommendations(String token)
          throws Exception {

        // 1. Récupérer l'identifiant de l'étudiant connecté grâce à son token JWT.
        Long userId = userClient.getCurrentUserId(token);

        // 2. Récupérer le profil de l'étudiant
        StudentProfile profile = userClient.getStudentProfile(userId, token);

        // 3. Récupérer ses catégories d'intérêt
        List<StudentInterest> interests =
                userClient.getStudentInterests(userId, token);

        // 4. Récupérer ses activités 'ses favoris, son historique et ses feedbacks via REST'
        List<Map<String, Object>> favorites =
                activityClient.getFavorites(userId, token);

        List<Map<String, Object>> history =
                activityClient.getHistory(userId, token);

        List<Map<String, Object>> feedbacks =
                activityClient.getFeedbacks(userId, token);

        // 5. Récupérer les formations via gRPC
        FormationListResponse formations =
                catalogGrpcClient.getAllFormations();

        // 6. Construire le prompt destiné à l'IA
        String prompt = buildPrompt(
                profile,
                interests,
                favorites,
                history,
                feedbacks,
                formations
        );

        // 7. Envoyer le prompt à Groq et retourne sa réponse.
        String groqResponse = groqClient.generateContent(prompt);

        // 8. Convertir la réponse JSON en objets Java
        List<GroqRecommendation> groqRecommendations =
            parseGroqResponse(groqResponse);

        // 9. Enregistrer les recommandations dans MySQL
        return saveRecommendations(
                userId,
                groqRecommendations,  
                        formations,
                        feedbacks
        );
    }

    // Jackson transforme automatiquement le tableau JSON en :List<GroqRecommendation>
    private List<GroqRecommendation> parseGroqResponse(String response)
            throws Exception {

        return objectMapper.readValue(
                response,
                new TypeReference<List<GroqRecommendation>>() {}
        );
    }


    @Transactional
    public List<RecommendationResponse> saveRecommendations(
            Long userId,
            List<GroqRecommendation> groqRecommendations,
                    FormationListResponse formations,
                    List<Map<String, Object>> feedbacks) {

        // Associer chaque identifiant à sa formation
        Map<Long, FormationMessage> formationMap = new HashMap<>();

        // Récupérer les identifiants des formations rejetées par l'étudiant
        Set<Long> rejectedFormationIds = new HashSet<>();

        for (Map<String, Object> feedback : feedbacks) {
                String status = String.valueOf(feedback.get("status"));

                if ("REJECTED".equalsIgnoreCase(status)) {
                        Long formationId = Long.valueOf(
                                        String.valueOf(feedback.get("formationId")));
                        rejectedFormationIds.add(formationId);
                }
        }

        // Créer une nouvelle génération de recommandations
        RecommendationBatch batch = RecommendationBatch.builder()
                .userId(userId)
                .build();

        batch = batchRepository.save(batch);

        for (FormationMessage formation : formations.getFormationsList()) {
            formationMap.put(formation.getId(), formation);
        }


        List<Recommendation> savedRecommendations = new ArrayList<>();
        Set<Long> processedFormationIds = new HashSet<>();

        // Parcourir les recommandations générées par Groq
        for (GroqRecommendation groqRecommendation : groqRecommendations) {

            Long formationId = groqRecommendation.getFormationId();

            // Vérifier que la formation existe et éviter les doublons
            if (formationMap.containsKey(formationId)
                            && !rejectedFormationIds.contains(formationId)
                            && processedFormationIds.add(formationId)) {

                Recommendation recommendation = Recommendation.builder()
                        .userId(userId)
                        .batch(batch)
                        .formationId(formationId)
                        .score(groqRecommendation.getScore())
                        .explanation(groqRecommendation.getExplanation())
                        .build();

                savedRecommendations.add(recommendation);
            }
        }

        // Enregistrer les recommandations dans MySQL
        List<Recommendation> saved =
                recommendationRepository.saveAll(savedRecommendations);

        // Transformer les entités en DTO
        List<RecommendationResponse> responses = new ArrayList<>();

        for (Recommendation recommendation : saved) {

            FormationMessage formation =
                    formationMap.get(recommendation.getFormationId());

            RecommendationResponse response = RecommendationResponse.builder()
                    .id(recommendation.getId())
                    .formationId(recommendation.getFormationId())
                    .formationTitle(formation.getTitle())
                    .formationDescription(formation.getDescription())
                    .level(formation.getLevel())
                    .durationHours(formation.getDurationHours())
                    .categoryName(formation.getCategoryName())
                    .score(recommendation.getScore())
                    .explanation(recommendation.getExplanation())
                    .createdAt(recommendation.getCreatedAt())
                    .build();

            responses.add(response);
        }

        return responses;
    }

    
    public List<RecommendationResponse> getRecommendations(String token) {

        // 1. Récupérer l'identifiant de l'étudiant connecté
        Long userId = userClient.getCurrentUserId(token);

        // Récupérer la dernière génération de l'étudiant
        RecommendationBatch latestBatch = batchRepository
                .findTopByUserIdOrderByCreatedAtDesc(userId)
                .orElse(null);

        // Récupérer uniquement les recommandations de cette génération
        List<Recommendation> recommendations;

        if (latestBatch == null) {
            recommendations = new ArrayList<>();
        } else {
            recommendations = recommendationRepository
                    .findByBatchId(latestBatch.getId());
        }

        // 3. Récupérer les formations depuis Catalog Service via gRPC
        FormationListResponse formations =
                catalogGrpcClient.getAllFormations();

        // 4. Associer chaque formation à son identifiant
        Map<Long, FormationMessage> formationMap = new HashMap<>();

        for (FormationMessage formation : formations.getFormationsList()) {
            formationMap.put(formation.getId(), formation);
        }

        // 5. Transformer les entités en DTO enrichis
        List<RecommendationResponse> responses = new ArrayList<>();

        for (Recommendation recommendation : recommendations) {

            FormationMessage formation =
                    formationMap.get(recommendation.getFormationId());

            // Ignorer les formations qui n'existent plus dans le catalogue
            if (formation == null) {
                continue;
            }

            RecommendationResponse response = RecommendationResponse.builder()
                    .id(recommendation.getId())
                    .formationId(recommendation.getFormationId())
                    .formationTitle(formation.getTitle())
                    .formationDescription(formation.getDescription())
                    .level(formation.getLevel())
                    .durationHours(formation.getDurationHours())
                    .categoryName(formation.getCategoryName())
                    .score(recommendation.getScore())
                    .explanation(recommendation.getExplanation())
                    .createdAt(recommendation.getCreatedAt())
                    .build();

            responses.add(response);
        }

        return responses;
    }

    public List<RecommendationBatchResponse> getRecommendationHistory(String token) {

        // 1. Récupérer l'identifiant de l'étudiant connecté
        Long userId = userClient.getCurrentUserId(token);

        // 2. Récupérer toutes ses générations, de la plus récente à la plus ancienne
        List<RecommendationBatch> batches =
                batchRepository.findByUserIdOrderByCreatedAtDesc(userId);

        // 3. Construire la réponse avec le nombre de recommandations de chaque génération
        List<RecommendationBatchResponse> responses = new ArrayList<>();

        for (RecommendationBatch batch : batches) {

            int recommendationCount =
                    recommendationRepository.findByBatchId(batch.getId()).size();

            RecommendationBatchResponse response =
                    RecommendationBatchResponse.builder()
                            .id(batch.getId())
                            .createdAt(batch.getCreatedAt())
                            .recommendationCount(recommendationCount)
                            .build();

            responses.add(response);
        }

        return responses;
    }

    // méthode qui permet de consulter une ancienne génération tout en vérifiant qu'elle appartient à l'étudiant connecté.
    public List<RecommendationResponse> getRecommendationsByBatch(
        Long batchId, String token) {

        // 1. Récupérer l'identifiant de l'étudiant connecté
        Long userId = userClient.getCurrentUserId(token);

        // 2. Vérifier que la génération appartient à cet étudiant
        RecommendationBatch batch = batchRepository
                .findByIdAndUserId(batchId, userId)
                .orElseThrow(() ->
                        new RuntimeException("Génération introuvable.")
                );

        // 3. Récupérer les recommandations de cette génération
        List<Recommendation> recommendations =
                recommendationRepository.findByBatchId(batch.getId());

        // 4. Récupérer les formations depuis Catalog Service via gRPC
        FormationListResponse formations =
                catalogGrpcClient.getAllFormations();

        // 5. Associer les formations à leurs identifiants
        Map<Long, FormationMessage> formationMap = new HashMap<>();

        for (FormationMessage formation : formations.getFormationsList()) {
            formationMap.put(formation.getId(), formation);
        }

        // 6. Transformer les entités en DTO
        List<RecommendationResponse> responses = new ArrayList<>();

        for (Recommendation recommendation : recommendations) {

            FormationMessage formation =
                    formationMap.get(recommendation.getFormationId());

            if (formation == null) {
                continue;
            }

            RecommendationResponse response = RecommendationResponse.builder()
                    .id(recommendation.getId())
                    .formationId(recommendation.getFormationId())
                    .formationTitle(formation.getTitle())
                    .formationDescription(formation.getDescription())
                    .level(formation.getLevel())
                    .durationHours(formation.getDurationHours())
                    .categoryName(formation.getCategoryName())
                    .score(recommendation.getScore())
                    .explanation(recommendation.getExplanation())
                    .createdAt(recommendation.getCreatedAt())
                    .build();

            responses.add(response);
        }

        return responses;
    }

}
