# 📸 Guide Complet de Capture des Écrans (Projet Smart E-Banking Microservices)

Ce guide fournit toutes les instructions pas à pas pour capturer les 34 captures d'écran attendues dans le `README.md`, avec les commandes de lancement, les URLs exactes, les requêtes à envoyer et les outils recommandés sous Linux.

---

## 🛠️ 1. Outils de Capture Recommandés sous Linux

Sous Ubuntu / Linux, vous pouvez capturer une zone précise de votre écran à l'aide de :
1. **Raccourci natif GNOME** : `Shift + Impr Écran` (ou `Maj + PrintScreen`) pour sélectionner directement un rectangle et le copier/sauvegarder.
2. **Utilitaire interactif** :
   ```bash
   gnome-screenshot -a
   ```
3. **Flameshot** (outil avancé d'annotation) :
   ```bash
   sudo apt-get install flameshot
   flameshot gui
   ```

> 💡 **Conseil d'organisation** : Enregistrez vos captures directement à la racine du projet sous les noms prévus (`img.png`, `img_1.png`, ..., `img_33.png`). Elles remplaceront automatiquement les placeholders dans le `README.md`.

---

## 🚀 2. Ordre de Démarrage des Microservices

Pour que l'écosystème fonctionne de bout en bout, démarrez les services dans l'ordre suivant dans des terminaux séparés :

### Étape 1 : Discovery Service (Eureka Server)
```bash
cd discovery-service
mvn spring-boot:run
```
- **Port** : `8761`
- **Dashboard** : `http://localhost:8761`

---

### Étape 2 : Customer Service
```bash
cd customer-service
mvn spring-boot:run
```
- **Port** : `8056`
- **Swagger UI** : `http://localhost:8056/swagger-ui/index.html`
- **MCP Server HTTP Streamable** : `http://localhost:8056/mcp`

---

### Étape 3 : EBank Service
```bash
cd ebank-service
mvn spring-boot:run
```
- **Port** : `8057`
- **Swagger UI** : `http://localhost:8057/swagger-ui/index.html`
- **Console H2** : `http://localhost:8057/h2-console`
- **MCP Server HTTP Streamable** : `http://localhost:8057/mcp`

---

### Étape 4 : Gateway Service
```bash
cd gateway-service
mvn spring-boot:run
```
- **Port** : `9999`
- **Routes exposées** :
  - `http://localhost:9999/customers`
  - `http://localhost:9999/accounts`

---

### Étape 5 : EBank Bot (Spring AI + Gemini + MCP + Discord + Telegram)
```bash
cd ebank-bot
# Définir vos clés d'environnement :
export GEMINI_API_KEY="votre-cle-gemini"
export DISCORD_TOKEN="votre-token-discord"   # optionnel si discord non utilisé
export TELEGRAM_TOKEN="votre-token-telegram" # optionnel si telegram non utilisé

mvn spring-boot:run
```
- **Port** : `8058`
- **Swagger UI** : `http://localhost:8058/swagger-ui/index.html`

---

### Étape 6 : Frontend Angular
```bash
cd angular-front
npm install
npm start
# ou ng serve
```
- **Port** : `4200`
- **Application** : `http://localhost:4200`

---

## 📋 3. Détail Pas à Pas des 34 Captures d'Écran

| Fichier Cible | Section | Service / Port | Action & URL à capturer | Description du contenu attendu |
| :--- | :--- | :--- | :--- | :--- |
| **`img.png`** | 1.1 Customer Service | `customer-service` (8056) | Ouvrir `http://localhost:8056/swagger-ui/index.html` | Page d'accueil Swagger UI montrant le contrôleur `customer-rest-controller` avec les endpoints GET `/customers` et GET `/customers/{id}`. |
| **`img_1.png`** | 1.1 Customer Service | `customer-service` (8056) | Dérouler `GET /customers` > "Try it out" > "Execute" | Réponse HTTP 200 contenant la liste JSON des 3 clients générés par `CommandLineRunner` (Mohamed, Imane, yassine). |
| **`img_2.png`** | 1.1 Customer Service | `customer-service` (8056) | Dérouler `GET /customers/{id}` > id `1` > "Execute" | Réponse HTTP 200 affichant le client avec id `1` (`name`: "Mohamed", `email`: "Mohamed@gmail.com"). |
| **`img_3.png`** | 1.2 EBank Service | `ebank-service` (8057) | Ouvrir `http://localhost:8057/swagger-ui/index.html` | Swagger UI du service EBank listant les endpoints de gestion des comptes bancaires. |
| **`img_4.png`** | 1.2 EBank Service | `ebank-service` (8057) | Dérouler `GET /accounts` > "Try it out" > "Execute" | Liste JSON des comptes bancaires générés avec `balance`, `type` (`CURRENT-ACCOUNT` / `SAVING-ACCOUNT`) et `customerId`. |
| **`img_5.png`** | 1.2 EBank Service | `ebank-service` (8057) | Dérouler `GET /accounts/{id}` > saisir un UUID de compte | Détail JSON du compte bancaire sélectionné. |
| **`img_6.png`** | 1.3 Gateway Service | `gateway-service` (9999) | Ouvrir dans le navigateur : `http://localhost:9999/customers` | Preuve du bon fonctionnement du routage statique/dynamique de la Gateway redirigeant vers le customer-service. |
| **`img_7.png`** | 1.4 Discovery Service | `discovery-service` (8761) | Ouvrir `http://localhost:8761` | Tableau de bord Eureka Server montrant les instances enregistrées : `CUSTOMER-SERVICE`, `EBANK-SERVICE`, `GATEWAY-SERVICE`. |
| **`img_8.png`** | 1.5 OpenFeign | `ebank-service` (8057) | `GET http://localhost:8057/accounts/{id}` (via Swagger ou Postman) | Objet `BankAccount` contenant l'objet `customer` complet non-null, récupéré dynamiquement via `CustomerRestClient` OpenFeign. |
| **`img_9.png`** | 1.5 OpenFeign via Gateway | `gateway-service` (9999) | `GET http://localhost:9999/accounts/{id}` dans le navigateur ou Postman | Accès au compte enrichi par OpenFeign en transitant par la Gateway sur le port `9999`. |
| **`img_10.png`** | 1.6 Resilience4j Fault Tolerance | `ebank-service` (8057) | **Arrêter `customer-service`** (`Ctrl+C`), puis relancer `GET http://localhost:8057/accounts/{id}` | Déclenchement de la méthode `@CircuitBreaker` fallback renvoyant le client par défaut (`name`: "Default Customer", `email`: "default@email.com"). |
| **`img_11.png`** | 2.2 Chatbot REST Test | `ebank-bot` (8058) | `GET http://localhost:8058/chat?query=Bonjour` dans Swagger ou navigateur | Envoi de la requête simple de salutation à l'agent conversationnel. |
| **`img_12.png`** | 2.2 Chatbot REST Test | `ebank-bot` (8058) | Réponse dans Swagger UI | Affichage de la réponse d'accueil générée par le modèle Spring AI Gemini. |
| **`img_13.png`** | 2.2 Chatbot REST Test | Postman / Navigateur | Vue brute de la réponse | Vue agrandie de la réponse d'assistance bancaire formatée. |
| **`img_14.png`** | 2.3 MCP Tool Calls | `ebank-bot` (8058) | Query : `http://localhost:8058/chat?query=Donne moi la liste des comptes bancaires` | Requête invitant l'agent AI à inspecter les comptes disponibles. |
| **`img_15.png`** | 2.3 MCP Tool Calls | `ebank-bot` (8058) | Réponse de l'agent | L'agent appelle automatiquement l'outil MCP `getAllBankAccounts` exposé par `ebank-service` et retourne la liste formatée. |
| **`img_16.png`** | 2.3 MCP Tool Calls | `ebank-bot` (8058) | Query : `http://localhost:8058/chat?query=Quelles sont les informations du client 1` | Requête demandant les détails du client numéro 1. |
| **`img_17.png`** | 2.3 MCP Tool Calls | `ebank-bot` (8058) | Réponse de l'agent | Exécution de l'outil MCP `getCustomerById` exposé par `customer-service` avec restitution de "Mohamed". |
| **`img_18.png`** | 2.3 System Message | `ebank-bot` | Code ou console montrant le System Prompt | Capture montrant la contrainte de rôle : l'agent doit se comporter strictement en assistant bancaire et refuser les questions hors sujet. |
| **`img_19.png`** | 2.3 Consultation Soldes | `ebank-bot` (8058) | Query : `http://localhost:8058/chat?query=Quel est le solde du compte [UUID]` | Réponse de l'agent donnant le montant et la devise du solde. |
| **`img_20.png`** | 2.3 Détails de Compte | `ebank-bot` (8058) | Query ciblant le type de compte (Courant / Épargne) | L'agent répond avec précision sur la nature du compte bancaire. |
| **`img_21.png`** | 2.3 Exécution Outil par Id | `ebank-bot` (8058) | Logs console de `ebank-bot` | Logs montrant l'appel MCP Tool `getBankAccountById` avec l'argument id. |
| **`img_22.png`** | 2.3 Test Hors Périmètre | `ebank-bot` (8058) | Query : `http://localhost:8058/chat?query=Quelle est la capitale de la France ?` | Test d'une question hors domaine financier. |
| **`img_23.png`** | 2.3 Refus Cadré | `ebank-bot` (8058) | Réponse de l'agent | L'agent refuse poliment de répondre en expliquant qu'il est uniquement habilité à assister sur les opérations bancaires. |
| **`img_24.png`** | 2.5 Discord Bot | Client Discord | Salon Discord avec le Bot | Interaction dans Discord : envoyer une commande ou mentionner le bot, qui répond avec les informations bancaires. |
| **`img_25.png`** | 2.4 Telegram Bot | Client Telegram | Conversation avec `@EbankBotarm` | Échange dans Telegram : envoi de questions bancaires et réception des réponses de l'agent en temps réel. |
| **`img_26.png`** | 3.1 Angular Setup | Terminal | Commande `ng serve` | Terminal affichant la compilation réussie du projet Angular sur `http://localhost:4200/`. |
| **`img_27.png`** | 3.1 Angular Navbar | Navigateur `http://localhost:4200` | Page d'accueil | Interface web affichant la barre de navigation Bootstrap avec les liens : *Accounts*, *Clients*, *Chatbot*. |
| **`img_28.png`** | 3.1 Angular Accounts | Navigateur `http://localhost:4200/accounts` | Tableau des comptes | Tableau moderne listant les comptes bancaires (ID, Solde, Type, Client ID) récupérés via la Gateway port 9999. |
| **`img_29.png`** | 3.2 Loading Spinner | Navigateur `http://localhost:4200/accounts` | Lors du rechargement de page | Affichage du spinner de chargement animé au centre de l'écran pendant l'exécution de la requête HTTP. |
| **`img_30.png`** | 3.3 Angular Chatbot UI | Navigateur `http://localhost:4200/bot` | Page du chatbot | Interface de discussion avec bulle de conversation, avatar de l'assistant et zone de saisie. |
| **`img_31.png`** | 3.3 Prompt Submission | Navigateur `http://localhost:4200/bot` | Saisie d'une question dans le chat | Question tapée dans l'input (ex: "Bonjour, liste mes comptes s'il te plaît"). |
| **`img_32.png`** | 3.3 Streaming Response | Navigateur `http://localhost:4200/bot` | Pendant la génération de réponse | Apparition progressive du texte mot par mot grâce au flux réactif SSE/Flux (`chatStream`). |
| **`img_33.png`** | 3.3 Markdown Rendering | Navigateur `http://localhost:4200/bot` | Fin de réponse de l'agent | Restitution finale enrichie avec titres, listes à puces Markdown et style épuré. |

---

## 💡 4. Astuces pour Remplacer Rapidement les Fichiers

1. Prenez la capture d'écran de la zone voulue.
2. Écrasez le fichier correspondant à la racine :
   ```bash
   # Exemple pour la capture 1
   mv /chemin/vers/capture.png ./img.png
   ```
3. Vérifiez le rendu instantanément dans votre éditeur ou sur GitHub !

