package com.recoia.recommendation.service;

import com.recoia.recommendation.client.GroqClient;
import com.recoia.recommendation.client.ActivityClient;
import com.recoia.recommendation.client.CatalogGrpcClient;
import com.recoia.recommendation.client.UserClient;
import com.recoia.recommendation.repository.RecommendationBatchRepository;
import com.recoia.recommendation.repository.RecommendationRepository;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import com.recoia.recommendation.dto.MostRecommendedFormationResponse;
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

        // Récupérer les noms des catégories à partir des formations
        Map<Long, String> categoryMap = new HashMap<>();

        for (FormationMessage formation : formations.getFormationsList()) {
                categoryMap.put(
                                formation.getCategoryId(),
                                formation.getCategoryName());
        }

        // Afficher les catégories sélectionnées avec leurs noms
        prompt.append("Centres d'intérêt sélectionnés :\n");

        for (StudentInterest interest : interests) {
                Long categoryId = interest.getCategoryId();

                prompt.append("- ")
                                .append(categoryMap.getOrDefault(
                                                categoryId,
                                                "Catégorie inconnue"))
                                .append(" (ID : ")
                                .append(categoryId)
                                .append(")\n");
        }

        prompt.append("\n");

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
                Analyse le profil de l'étudiant et sélectionne les formations les plus pertinentes en tenant compte de l'ensemble de ses informations.

                RÈGLES PRIORITAIRES DE SÉLECTION :

                1. CENTRES D'INTÉRÊT :
                Les catégories sélectionnées par l'étudiant constituent le critère
                de priorité le plus élevé.

                Privilégie fortement les formations appartenant aux catégories
                choisies par l'étudiant.

                2. DOMAINE D'ÉTUDES :
                Le domaine d'études est une information complémentaire importante.
                Il s'agit d'un texte libre renseigné par l'étudiant et non d'une
                catégorie du catalogue.

                Utilise ce domaine pour identifier les formations qui peuvent
                contribuer à son parcours académique ou professionnel.

                Tu peux recommander des formations appartenant à d'autres
                catégories que ses centres d'intérêt si elles sont réellement
                pertinentes par rapport à son domaine d'études.

                3. COMBINAISON DES CRITÈRES :
                Privilégie les formations qui correspondent simultanément aux
                centres d'intérêt et au domaine d'études.

                Une formation correspondant aux centres d'intérêt doit être
                privilégiée.

                Une formation située dans une autre catégorie peut également
                être recommandée si son contenu est pertinent pour le domaine
                d'études de l'étudiant.

                Évite les formations sans lien réel avec les centres d'intérêt,
                le domaine d'études ou les activités de l'étudiant.

                4. NIVEAU D'ÉTUDES :
                Prends en considération le niveau d'études de l'étudiant afin
                de proposer des formations adaptées à ses connaissances et
                à son parcours.

                5. FAVORIS ET HISTORIQUE :
                Utilise les favoris et l'historique de consultation pour
                identifier les sujets et les domaines qui intéressent davantage
                l'étudiant.

                Privilégie les formations similaires aux formations qu'il a
                ajoutées à ses favoris ou consultées, lorsqu'elles sont
                pertinentes pour son profil.

                6. FEEDBACKS :
                - ACCEPTED : renforce la priorité des formations similaires
                à celles que l'étudiant a acceptées.
                - REJECTED : exclue la formation rejetée des recommandations.

                7. NOMBRE DE RECOMMANDATIONS :
                Retourne au maximum 5 formations.

                Tu peux retourner moins de 5 formations si les autres ne sont
                pas suffisamment pertinentes.

                Ne complète jamais artificiellement la liste pour atteindre
                5 recommandations.

                Si aucune formation ne correspond aux critères, retourne [].

                8. VALIDITÉ :
                Utilise uniquement les identifiants des formations disponibles.

                Ne recommande pas une formation inexistante ou rejetée.

                N'invente aucune information concernant les formations.

                9. SCORES :
                Attribue à chaque formation un score compris entre 0 et 1
                reflétant sa pertinence globale par rapport au profil,
                aux intérêts et aux activités de l'étudiant.

                Les formations les plus pertinentes doivent obtenir
                les scores les plus élevés.

                Retourne uniquement un tableau JSON valide, sans Markdown,
                avec cette structure :

                [
                {
                "formationId": 1,
                "score": 0.95,
                "explanation": "Explication de la recommandation"
                }
                ]

                L'explication doit être personnalisée et préciser brièvement
                pourquoi la formation correspond au profil de l'étudiant.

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

            if (response == null || response.isBlank()) {
                    throw new IllegalStateException(
                                    "Groq n'a retourné aucune recommandation. Veuillez réessayer plus tard.");
            }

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

    // Récupérer les 5 formations les plus recommandées
    public List<MostRecommendedFormationResponse> getMostRecommendedFormations() {

            // 1. Récupérer les 5 formations les plus recommandées depuis la BDD
            List<Object[]> statistics = recommendationRepository
                            .findMostRecommendedFormations(PageRequest.of(0, 5));

            // 2. Récupérer les formations du catalogue via gRPC
            FormationListResponse formations = catalogGrpcClient.getAllFormations();

            // 3. Associer chaque formation à son identifiant
            Map<Long, FormationMessage> formationMap = new HashMap<>();

            for (FormationMessage formation : formations.getFormationsList()) {
                    formationMap.put(formation.getId(), formation);
            }

            // 4. Construire la liste des statistiques
            List<MostRecommendedFormationResponse> responses = new ArrayList<>();

            for (Object[] row : statistics) {

                    Long formationId = ((Number) row[0]).longValue();
                    long total = ((Number) row[1]).longValue();

                    FormationMessage formation = formationMap.get(formationId);

                    // Ignorer les formations absentes du catalogue
                    if (formation != null) {

                            responses.add(new MostRecommendedFormationResponse(
                                            formationId,
                                            formation.getTitle(),
                                            total));
                    }
            }

            return responses;
    }

}
