# Architecture du Système — Smart E-Banking

> Ce document décrit les composants, les flux de données et la configuration locale de **Smart E-Banking**.

---

## 1. Vue d’ensemble (High-Level Design)

L’application repose sur des microservices Spring. Les routes publiques locales passent par Spring Cloud Gateway. Le service de comptes utilise Eureka et OpenFeign pour retrouver le service clients. Les fonctions de crédit et de notification utilisent des routes statiques vers les ports locaux.

```mermaid
flowchart LR
    UI["Angular"] -->|"Gestion et assistant"| G["Spring Cloud Gateway"]
    UI <-->|"Connexion OIDC"| K["Keycloak"]
    G --> C["Service clients"]
    G --> A["Service de comptes"]
    G --> B["Bot E-Bank et assistant IA"]
    G --> L["Service de crédit"]
    G --> N["Service de notifications"]
    A -->|"OpenFeign + Resilience4j"| C
    B -->|"Outils MCP clients"| C
    B -->|"Outils MCP comptes"| A
    B -->|"Outils MCP crédit"| L
    B -->|"Client credentials"| K
    T["Telegram et Discord"] <-->|"Messages"| B
    L -->|"Événements de crédit"| Q["Kafka"]
    Q -->|"Décisions"| N
```

---

## 2. Composants Principaux

| Composant | Technologie | Rôle & Responsabilités |
| :--- | :--- | :--- |
| **Frontend** · `4200` | Angular, TypeScript, RxJS | Comptes, clients, chat et espace crédit. |
| **Découverte** · `8761` | Netflix Eureka | Registre d’instances utilisé par la découverte des services. |
| **Passerelle** · `9999` | Spring Cloud Gateway, WebFlux | Routage des préfixes `/CUSTOMER-SERVICE`, `/EBANK-SERVICE` et `/EBANK-BOT` ainsi que des API crédit et notifications. |
| **Clients** · `8056` | Spring Data JPA, H2, MCP | Gestion des clients et outils de consultation ou de création. |
| **Comptes** · `8057` | Spring Data JPA, H2, OpenFeign | Gestion des comptes et récupération du titulaire avec repli Resilience4j. |
| **Agent et bots** · `8058` | Spring AI, Gemini, TelegramBots, JDA | Réponses du chat web ou des bots. Le parcours de crédit Telegram appelle les outils dédiés du service de crédit. |
| **Crédit** · `8059` | Spring MVC, JDBC, H2, Kafka, MCP | Validation, demandes, agrégation conseiller, décisions et publication des événements. |
| **Notifications** · `8060` | Spring MVC, JDBC, H2, Kafka | Lecture des décisions et consultation des notifications par le client. |
| **Infrastructure** · `8181` et `9092` | Keycloak et Apache Kafka | Émission de jetons et transport des événements de crédit. |

---

## 3. Flux de données (Data Workflow)

Le client valide la demande dans Angular ou confirme son brouillon dans une conversation Telegram privée. Le bot associe l’identité Telegram à un compte E-Bank grâce à un code à usage unique. Le même service enregistre les demandes des deux canaux.

```mermaid
sequenceDiagram
    autonumber
    actor Client
    participant UI as Angular
    participant G as Passerelle HTTP
    participant L as Service de crédit
    participant DB as H2 crédit
    participant Q as Kafka
    participant N as Notifications
    actor Advisor as Conseiller

    Client->>UI: Confirme le dépôt
    UI->>G: POST /api/credits avec JWT
    G->>L: Transmet la requête et le jeton
    L->>DB: Enregistre la demande et l’événement CREATED
    L-->>UI: Renvoie la référence et le statut PENDING
    Advisor->>UI: Saisit le motif et décide
    UI->>G: POST /api/credits/advisor/{reference}/decision
    G->>L: Transmet la décision et le jeton conseiller
    L->>DB: Enregistre la décision et l’événement DECIDED
    L->>Q: Publie les événements après validation de la transaction
    Q->>N: Transmet la décision
    N->>N: Enregistre une notification par eventId
    UI->>G: GET /api/notifications
    G->>N: Recherche les notifications du sujet JWT
    N-->>UI: Renvoie les notifications du client
```

---

## 4. Modèle de données & Stockage

- Les services clients et comptes utilisent deux bases H2 en mémoire. Un compte conserve l’identifiant du client et enrichit sa réponse avec le titulaire obtenu par OpenFeign.
- Le crédit utilise par défaut `data/credit.mv.db` pour les demandes, les associations Telegram et la table de publication `credit_outbox`. L’association et les codes à usage unique disposent de tables distinctes. Une soumission répétée avec le même identifiant renvoie la demande d’origine si les données concordent.
- Les notifications utilisent `data/notifications.mv.db`. La table `credit_notification` applique une clé primaire sur `event_id` pour dédupliquer les décisions rejouées.
- Le service crédit crée le topic `ebank.credit.events.v1` avec trois partitions et une réplique par défaut. La référence de la demande sert de clé Kafka. Le groupe `ebank-credit-notifications-v1` reprend les offsets enregistrés.

---

## 5. Sécurité & Déploiement

- Angular utilise OpenID Connect avec le domaine Keycloak `ebank`. Les services crédit et notifications valident l’émetteur et l’audience `ebank-api`. Les routes sont réparties entre les rôles `CLIENT`, `CONSEILLER` et `TELEGRAM_BOT`. Chaque lecture client est filtrée par le sujet du jeton ou l’association Telegram.
- `compose.yaml` démarre Keycloak et Kafka en mode local. Le script `scripts/run-credit.sh` construit et lance les applications Java et Angular sur la machine hôte.
- Les captures sont réunies dans la [galerie](SCREENSHOTS.md). Les étapes de contrôle du crédit figurent dans le [guide de démonstration](CREDIT.md).

---

[Retour au README principal](../README.md)
