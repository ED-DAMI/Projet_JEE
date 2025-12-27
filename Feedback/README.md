# FeedbackService - Microservice de Gestion des Feedbacks

## 📋 Description
Service de gestion des feedbacks avec notifications temps réel (WebSocket).

## 🚀 Prérequis
- Java 17+
- PostgreSQL 15+
- Maven 3.8+

## ⚙️ Configuration

### 1. Base de Données
Créer la base de données PostgreSQL :
```sql
CREATE DATABASE feedback_db;
```

### 2. Variables d'Environnement
Configurer dans `application.yml` :
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/feedback_db
    username: postgres
    password: VOTRE_MOT_DE_PASSE

jwt:
  secret: Keycloak utilise RS256 (clés asymétriques) au lieu de HS256 (secret partagé).
```

### 3. Ports
- Service : `8083`
- PostgreSQL : `5432`

## 🔐 Authentification
Le service utilise JWT fourni par **PersonnelService** (Keycloak).

Les tokens doivent contenir :
- `userId` (Long)
- `email` (String)
- `roles` (List<String>) : `APPRENANT`, `INSTRUCTOR`, `ADMIN`

## 📡 Endpoints REST

### Feedbacks
- `POST /api/v1/feedbacks` - Créer un feedback (APPRENANT)
- `GET /api/v1/feedbacks/my-feedbacks` - Voir mes feedbacks (APPRENANT)
- `GET /api/v1/feedbacks/{id}` - Voir un feedback
- `PUT /api/v1/feedbacks/{id}` - Modifier un feedback (APPRENANT avant réponse / ADMIN)
- `DELETE /api/v1/feedbacks/{id}` - Supprimer un feedback (APPRENANT avant réponse / ADMIN)
- `GET /api/v1/feedbacks/formation/{formationId}` - Feedbacks d'une formation (INSTRUCTOR/ADMIN)

### Réponses
- `POST /api/v1/feedbacks/{feedbackId}/responses` - Ajouter une réponse (INSTRUCTOR/ADMIN)
- `PUT /api/v1/feedbacks/{feedbackId}/responses/{responseId}` - Modifier une réponse
- `DELETE /api/v1/feedbacks/{feedbackId}/responses/{responseId}` - Supprimer une réponse

## 🔌 WebSocket
Endpoint : `ws://localhost:8083/ws`

### Canaux de notification
- `/topic/formation/{formationId}` - Notifications d'une formation
- `/queue/apprenant/{apprenantId}` - Notifications d'un apprenant
- `/topic/feedback/{feedbackId}` - Notifications d'un feedback
- `/topic/instructors` - Broadcast aux instructeurs

### Test WebSocket
Ouvrir : `http://localhost:8083/websocket-test.html`

## 🔗 Communication Inter-Services

### FormationService (À IMPLÉMENTER)
Le service doit appeler FormationService pour :
- Vérifier qu'une formation existe
- Vérifier qu'un apprenant est inscrit
- Vérifier qu'un instructeur enseigne la formation

### PersonnelService (GraphQL)
Le service reçoit les JWT générés par PersonnelService/Keycloak.

## 🧪 Lancer le Service
```bash
mvn clean spring-boot:run
```

## 📦 Build pour Production
```bash
mvn clean package
java -jar target/feedback-service-1.0.0.jar
```

## 🐛 Troubleshooting

### Erreur : "null value in column status"
Vérifiez que `@Builder.Default` est présent sur les champs avec valeurs par défaut.

### Erreur : "Access Denied"
Vérifiez que le token JWT est valide et contient les rôles nécessaires.

### WebSocket ne se connecte pas
Vérifiez que les endpoints `/ws/**` sont autorisés dans SecurityConfig.

## 👥 Intégration avec le Projet Principal

### Communication REST avec FormationService
Décommenter les appels dans `FeedbackService` et `FeedbackResponseService` :
```java
// Vérification avec FormationService
Boolean formationExists = formationClient.formationExists(request.getFormationId());
```

Configuration dans `application.yml` :
```yaml
services:
  formation-service:
    url: http://localhost:8082
```

### Communication GraphQL avec PersonnelService
À implémenter si nécessaire pour récupérer des infos utilisateurs.

## 📝 TODO pour Intégration Complète
- [ ] Activer les appels REST vers FormationService
- [ ] Tester avec les vrais JWT de Keycloak
- [ ] Configurer Kafka pour événements asynchrones (optionnel)
- [ ] Tests d'intégration avec les autres services

## 📊 Structure du Projet
```
feedback-service/
├── src/main/java/org/yolearn/feedbackservice/
│   ├── config/           # Configuration (Security, WebSocket)
│   ├── controller/       # Controllers REST et WebSocket
│   ├── dto/              # DTOs request/response
│   ├── event/            # Événements WebSocket
│   ├── exception/        # Gestion des exceptions
│   ├── model/            # Entités JPA
│   ├── repository/       # Repositories Spring Data
│   ├── security/         # JWT Filter, UserPrincipal
│   └── service/          # Logique métier
└── src/main/resources/
    ├── static/           # Page de test WebSocket
    └── application.yml   # Configuration
```

## 📞 Contact
Pour toute question, contactez l'équipe de développement.