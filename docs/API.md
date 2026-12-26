# Référence API — Smart E-Banking

> Principales routes HTTP de la plateforme dans la configuration locale.

| Accès | URL |
| :--- | :--- |
| **Passerelle** | `http://localhost:9999` |
| **Swagger · Clients** | [`http://localhost:8056/swagger-ui/index.html`](http://localhost:8056/swagger-ui/index.html) |
| **Swagger · Comptes** | [`http://localhost:8057/swagger-ui/index.html`](http://localhost:8057/swagger-ui/index.html) |

Les opérations bancaires et de crédit échangent du JSON. Les routes de chat renvoient du texte brut.

---

## Authentification

Les routes crédit et notifications attendent un JWT émis par Keycloak dans le domaine `ebank`, avec l’audience `ebank-api`.

```http
Authorization: Bearer <votre_token_jwt>
```

| Périmètre | Rôle |
| :--- | :--- |
| Demandes et notifications du compte connecté, liaison Telegram | `CLIENT` |
| Tableau de bord et décisions | `CONSEILLER` |
| Outils MCP du crédit sur le port `8059`, utilisés par le bot | `TELEGRAM_BOT` |

Les contrôleurs clients, comptes et chat sont accessibles sans jeton dans la configuration locale.

---

## Endpoints Principaux

### 1. Clients

| Méthode | Route via la passerelle | Description |
| :--- | :--- | :--- |
| `GET` | `/CUSTOMER-SERVICE/customers` | Liste les clients. |
| `GET` | `/CUSTOMER-SERVICE/customers/{id}` | Retourne le client correspondant à l’identifiant numérique. |
| `POST` | `/CUSTOMER-SERVICE/customers` | Enregistre un client avec les champs `name` et `email`. |

#### Exemple de corps de requête

```json
{
  "name": "Nadia Démo",
  "email": "nadia@example.org"
}
```

#### Réponse de succès (`200 OK`)

La réponse de création contient le client enregistré avec son `id` généré. La liste renvoie un tableau de ces objets.

---

### 2. Comptes bancaires

| Méthode | Route | Description |
| :--- | :--- | :--- |
| `GET` | `/EBANK-SERVICE/accounts` via la passerelle | Liste les comptes. |
| `GET` | `/EBANK-SERVICE/accounts/{id}` via la passerelle | Retourne un compte par UUID et les informations du titulaire. |
| `POST` | `http://localhost:8057/` sur le service | Enregistre un compte avec `balance`, `type` et `customerId`. |

#### Corps de la requête (Request Body)

```json
{
  "balance": 2500,
  "type": "CURRENT-ACCOUNT",
  "customerId": 1
}
```

Les données de démonstration utilisent les types `CURRENT-ACCOUNT` et `SAVING-ACCOUNT`. La réponse de création contient un `id` généré et la date `createdAt`.

---

### 3. Assistant conversationnel

| Méthode | Route via la passerelle | Description |
| :--- | :--- | :--- |
| `GET` | `/EBANK-BOT/chat` | Renvoie la réponse complète en `text/plain`. |
| `GET` | `/EBANK-BOT/chatStream` | Renvoie des fragments de texte au fil de la génération. |

#### Paramètres de requête (Query Params)

- `query` est facultatif et vaut `Bonjour` par défaut.
- `conversationId` est facultatif et vaut `default` par défaut.

```bash
curl --get --no-buffer http://localhost:9999/EBANK-BOT/chatStream \
  --data-urlencode 'query=Liste les types de comptes bancaires' \
  --data-urlencode 'conversationId=demo-documentation'
```

L’appel du modèle nécessite `GEMINI_API_KEY`.

---

### 4. Demandes de crédit

| Méthode | Route via la passerelle | Rôle | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/credits` | `CLIENT` | Soumet une demande. Le statut initial est `PENDING` et la réponse HTTP est `201`. |
| `GET` | `/api/credits` | `CLIENT` | Liste les demandes du compte connecté. |
| `GET` | `/api/credits/{reference}` | `CLIENT` | Consulte une demande du compte à partir de son UUID. |
| `GET` | `/api/credits/advisor/dashboard` | `CONSEILLER` | Retourne les demandes, les compteurs et le délai moyen de décision en secondes. Filtres facultatifs `from` et `to` au format `AAAA-MM-JJ`, bornes incluses en UTC. |
| `POST` | `/api/credits/advisor/{reference}/decision` | `CONSEILLER` | Décide d’une demande en attente et renvoie son état mis à jour. |

#### Corps de la requête (Request Body)

Dépôt Angular avec un UUID unique `submissionId`, un montant strictement positif jusqu’à 999 999 999 999,99 avec au plus deux décimales, et une durée de 1 à 360 mois.

```json
{
  "submissionId": "4e34d171-bd1d-45d7-91ca-c4a934d042d5",
  "amount": 18000,
  "durationMonths": 24
}
```

Décision avec le statut `ACCEPTED` ou `REFUSED` et un motif de 1 à 500 caractères.

```json
{
  "status": "ACCEPTED",
  "reason": "Le dossier satisfait les critères de la démonstration."
}
```

#### Réponse de succès (`200 OK` / `201 Created`)

Une demande contient `reference`, `customerLabel`, `amount`, `durationMonths`, `channel`, `status`, `submittedAt`, `decidedAt` et `decisionReason`. Le canal est `ANGULAR` ou `TELEGRAM`. La date de décision et le motif sont nuls tant que la demande est en attente.

---

### 5. Liaison Telegram et notifications

| Méthode | Route via la passerelle | Rôle | Réponse |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/credits/telegram` | `CLIENT` | `200` avec le booléen `linked`. |
| `POST` | `/api/credits/telegram/code` | `CLIENT` | `200` avec `code` et `expiresAt`. Le code à usage unique expire après cinq minutes. |
| `DELETE` | `/api/credits/telegram` | `CLIENT` | `204` après retrait de l’association. |
| `GET` | `/api/notifications` | `CLIENT` | `200` avec la liste des décisions notifiées pour le compte connecté. |

Une notification contient `eventId`, `reference`, `status`, `reason` et `decidedAt`. Le bot utilise le serveur MCP interne (`http://localhost:8059/mcp` par défaut) pour l’association, la vérification d’identité, le dépôt confirmé et le suivi.

---

## Codes de statut et d’erreurs

| Code HTTP | Signification | Description |
| :--- | :--- | :--- |
| `200 OK` | Succès | Lecture ou action traitée. |
| `201 Created` | Créé | Dépôt de crédit accepté par l’API. |
| `204 No Content` | Aucun contenu | Association Telegram supprimée. |
| `400 Bad Request` | Requête invalide | Montant, durée, motif ou dates invalides. |
| `401 Unauthorized` | Authentification requise | JWT absent ou invalide sur une route protégée. |
| `403 Forbidden` | Accès refusé | Le rôle du jeton ne permet pas l’action. |
| `404 Not Found` | Demande introuvable | La référence de crédit est absente ou appartient à un autre client. |
| `409 Conflict` | Conflit | La demande a déjà été traitée, le code de confirmation est réutilisé avec d’autres données ou une association Telegram existe déjà. |

---

[Retour au README principal](../README.md)
