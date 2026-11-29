# RecoIA — Plateforme intelligente de recommandation de formations

## 1. Présentation du projet

**RecoIA** est une plateforme web intelligente destinée aux étudiants, conçue pour les aider à découvrir des formations adaptées à leur profil académique, leurs centres d'intérêt et leurs préférences.

La plateforme propose un système de recommandation intelligent qui analyse plusieurs informations concernant l'étudiant, notamment son niveau d'études, son domaine d'études, ses catégories d'intérêt, ses favoris, son historique de consultation et ses feedbacks sur les recommandations précédentes.

RecoIA repose sur une architecture microservices permettant de séparer les différentes responsabilités de l'application, d'améliorer l'organisation du système et de faciliter son évolution.

Le projet intègre également une interface dédiée aux administrateurs permettant de gérer le catalogue de formations et de suivre les statistiques de la plateforme.

## 2. Objectifs du projet

Les principaux objectifs de RecoIA sont :

- Faciliter la recherche et la découverte de formations adaptées aux étudiants.
- Personnaliser les recommandations en fonction du profil et des préférences de chaque étudiant.
- Exploiter l'intelligence artificielle pour améliorer la pertinence des recommandations.
- Permettre aux étudiants de gérer leurs favoris, leur historique et leurs feedbacks.
- Proposer une interface d'administration pour gérer les formations et suivre les statistiques.
- Mettre en œuvre une architecture microservices avec des mécanismes de communication entre les services.

## 3. Fonctionnalités de l'application

### Espace étudiant

- Inscription et authentification sécurisée.
- Gestion du profil étudiant.
- Définition du niveau d'études et du domaine d'études.
- Sélection de plusieurs catégories d'intérêt.
- Consultation et recherche de formations.
- Filtrage des formations selon différents critères.
- Consultation des détails d'une formation.
- Ajout et suppression des formations dans les favoris.
- Évaluation des formations.
- Génération de recommandations personnalisées grâce à l'intelligence artificielle.
- Acceptation ou rejet des recommandations.
- Consultation des recommandations personnalisées.

### Espace administrateur

- Tableau de bord administratif.
- Consultation des statistiques de la plateforme.
- Gestion du catalogue de formations : ajout, modification et suppression.
- Gestion des catégories de formations.
- Importation de formations à partir de fichiers CSV.
- Gestion des images associées aux formations.
- Consultation des statistiques.

## 4. Technologies utilisées

### Frontend

| Technologie | Utilisation |
|---|---|
| Angular 22 | Développement de l'interface web |
| TypeScript | Logique frontend |
| HTML | Structure des interfaces |
| SCSS | Mise en forme et styles |
| Angular Router | Navigation entre les interfaces |
| HTTP Client | Communication avec le backend |

### Backend

| Technologie | Utilisation |
|---|---|
| Java 23 | Langage de développement backend |
| Spring Boot 4 | Développement des microservices |
| Spring Security | Sécurisation des services |
| JWT | Authentification et gestion des autorisations |
| Spring Cloud Gateway | Point d'entrée de l'application backend |
| Spring Cloud Netflix Eureka | Découverte et enregistrement des services |
| Spring Cloud Config | Gestion centralisée de la configuration |
| Spring Data JPA / Hibernate | Persistance et accès aux données |
| MySQL | Stockage des données |
| gRPC / Protocol Buffers | Communication entre services |
| GraphQL | Accès aux données du catalogue via l'API GraphQL |
| Apache Commons CSV | Importation des formations à partir de fichiers CSV |

### Intelligence artificielle

| Technologie | Utilisation |
|---|---|
| Groq API | Accès au modèle d'intelligence artificielle |
| `openai/gpt-oss-20b` | Analyse du profil et génération des recommandations |

## 5. Architecture du projet

RecoIA utilise une architecture microservices. Le frontend Angular communique avec le backend à travers une API Gateway. Les différents services backend sont indépendants et assurent des responsabilités spécifiques.


```text
RecoIA/
├── backend/
│   ├── discovery-server/
│   ├── config-server/
│   ├── api-gateway/
│   ├── user-service/
│   ├── catalog-service/
│   ├── activity-service/
│   └── recommendation-service/
│
├── frontend/
│   └── recoia-frontend/
│
├── configurations/
│
├── .gitignore
└── README.md
```

### Composants de l'architecture

#### Frontend Angular

Le frontend constitue la partie visible de l'application. Il permet aux étudiants et aux administrateurs d'interagir avec les fonctionnalités de RecoIA.

Il communique avec les services backend à travers l'API Gateway, en utilisant des requêtes HTTP.

#### API Gateway

L'API Gateway constitue le point d'entrée principal du backend.

Elle assure notamment :

- Le routage des requêtes vers les microservices concernés.
- La centralisation de l'accès aux APIs.
- La gestion de certaines vérifications liées à l'authentification JWT.
- La configuration des échanges entre le frontend et le backend.

#### User Service

Le User Service est responsable de la gestion des utilisateurs.

Il assure :

- L'inscription et la gestion des utilisateurs.
- L'authentification et les informations liées à l'identité.
- La gestion du profil étudiant.
- La gestion des niveaux d'études et des domaines d'études.
- La gestion des catégories d'intérêt sélectionnées par les étudiants.
- La gestion des rôles étudiants et administrateurs.

#### Catalog Service

Le Catalog Service est responsable de la gestion du catalogue de formations.

Il assure :

- La gestion des formations.
- La gestion des catégories.
- La recherche et le filtrage des formations.
- La gestion des images des formations.
- L'importation de formations à partir de fichiers CSV.
- La mise à disposition des données du catalogue via REST, gRPC et GraphQL.

#### Activity Service

Le Activity Service permet de gérer les interactions des étudiants avec les formations.

Il assure :

- La gestion des favoris.
- L'enregistrement de l'historique de consultation.
- La gestion des évaluations.
- La gestion des feedbacks sur les recommandations.
- L'enregistrement des recommandations acceptées et rejetées.

#### Recommendation Service

Le Recommendation Service est responsable de la génération et de la gestion des recommandations personnalisées.

Il assure :

- La récupération des informations du profil étudiant.
- La récupération des catégories d'intérêt.
- La récupération des favoris et de l'historique.
- La récupération des feedbacks précédents.
- La récupération des formations disponibles.
- L'interaction avec le modèle d'intelligence artificielle via Groq.
- L'analyse des résultats générés.
- L'enregistrement des recommandations et de leurs scores.

#### Eureka Server

Eureka est utilisé pour l'enregistrement et la découverte des microservices.

Les services backend peuvent s'enregistrer auprès du serveur Eureka et découvrir les autres services enregistrés, ce qui facilite la communication entre les composants.

#### Config Server

Le Config Server permet de centraliser la configuration des différents microservices à partir d'un dépôt ou d'une source de configuration commune.

Il facilite la gestion des paramètres de configuration de l'application.

## 6. Système de recommandation intelligent

RecoIA intègre un système de recommandation basé sur l'intelligence artificielle afin de proposer des formations adaptées à chaque étudiant.

### Modèle d'intelligence artificielle utilisé

Le projet utilise le modèle **`openai/gpt-oss-20b`**, accessible via l'API Groq.

Groq est utilisé comme fournisseur d'accès au modèle, permettant au Recommendation Service d'envoyer des informations structurées et de recevoir des recommandations générées par le modèle.


## 7. Communication entre les services

RecoIA utilise plusieurs mécanismes de communication :

### REST

La communication REST est utilisée pour les échanges entre le frontend et le backend via l'API Gateway, ainsi que pour certains échanges entre les microservices.

Elle permet aux services d'exposer des endpoints HTTP afin de récupérer ou de manipuler les données.

### gRPC

gRPC est utilisé pour la communication entre le Recommendation Service et le Catalog Service afin de récupérer les formations disponibles.

Cette communication repose sur Protocol Buffers, qui permettent de définir les structures des messages et les contrats de communication entre les services.

### GraphQL

GraphQL est également exposé par le Catalog Service pour permettre l'accès aux données du catalogue à travers des requêtes GraphQL.

## 8. Sécurité

La sécurité de RecoIA repose notamment sur :

- Spring Security.
- L'authentification basée sur JWT.
- La gestion des rôles `STUDENT` et `ADMIN`.
- La sécurisation des endpoints backend.
- La vérification des droits d'accès aux ressources.
- La transmission du token d'authentification lors des requêtes protégées.

Les utilisateurs authentifiés peuvent accéder aux fonctionnalités correspondant à leurs rôles.

---

**RecoIA — Une plateforme intelligente pour guider les étudiants vers les formations qui leur correspondent.**
