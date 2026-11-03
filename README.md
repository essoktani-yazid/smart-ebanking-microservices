# 🏦 Plateforme Bancaire Distribuée & Agent IA (Smart E-Banking)
### Auteur : ESSOKTANI Yazid
### Master : SDIA2 | Systèmes Distribués & Intelligence Artificielle
### Année universitaire : 2026/2027

> 📖 **Guide de reproduction des captures** : Consultez le guide pas à pas dans [docs/SCREENSHOTS_GUIDE.md](docs/SCREENSHOTS_GUIDE.md) détaillant la procédure pour chaque écran.

---

## 📌 Vue d'Ensemble du Projet

Cette plateforme bancaire distribuée implémente une architecture microservices d'entreprise complète, résiliente et intelligente :
- **Architecture Microservices** : Découpage modulaire avec **Spring Boot 4 / 3.x** et **Spring Cloud** (Eureka, Gateway réactive).
- **Communication & Tolérance aux Pannes** : Appels inter-services déclaratifs avec **OpenFeign** et disjoncteur **Resilience4j Circuit Breaker** avec fallback.
- **Intelligence Artificielle & MCP** : Agent conversationnel basé sur **Spring AI (Google Gemini 3.5 Flash-Lite)** exposé via le protocole **Model Context Protocol (MCP)** en HTTP Streamable.
- **Canaux Multi-Plateformes** : Accès direct via bots **Telegram** et **Discord**.
- **Interface Utilisateur Moderne** : Frontend **Angular 19** respectant le design system **Clean Light UI** (Bento Grid, mode clair pleine largeur, modales givrées, tiroir coulissant et streaming réactif WebFlux).

---

# Partie 1 : Microservices Backend, Découverte & Passerelle

Objectifs de cette partie :
- Développer le service de gestion des clients (**Customer-Service**) avec persistance H2.
- Développer le service de gestion des comptes bancaires (**EBank-Service**).
- Enregistrer dynamiquement tous les services sur **Netflix Eureka Discovery Server**.
- Fédérer les accès et gérer le routage dynamique via **Spring Cloud Gateway**.
- Documenter et tester les services via les interfaces interactives **OpenAPI / Swagger UI**.

---

#### 1.1 Service de Découverte (Eureka Discovery Server)

- Création du module `discovery-service` avec la dépendance Eureka Server.
- Annotation `@EnableEurekaServer` et configuration du port `8761`.
- Enregistrement automatique de tous les microservices applicatifs.

> 📸 **Capture 01** : *Tableau de bord Eureka Server (`http://localhost:8761`) listant l'ensemble des instances enregistrées (`CUSTOMER-SERVICE`, `EBANK-SERVICE`, `GATEWAY-SERVICE`, `EBANK-BOT`) en état `UP`.*  
![Eureka Service Registry](docs/screenshots/01-eureka-service-registry.png)

> 💡 **Comment prendre cette capture :**
> - **Nom du fichier** : `docs/screenshots/01-eureka-service-registry.png`
> - **URL à ouvrir** : `http://localhost:8761` (ou `http://51.170.134.81:8761`)
> - **Action** : Ouvrez la page d'accueil d'Eureka Server dans votre navigateur.
> - **À cadrer** : La section *"Instances currently registered with Eureka"* montrant les microservices enregistrés en vert avec le statut `UP`.

---

#### 1.2 Passerelle Unifiée (Spring Cloud Gateway)

- Configuration de la Gateway sur le port `9999` avec `DiscoveryClientRouteDefinitionLocator` pour un routage dynamique vers les services enregistrés.
- Activation de la configuration globale CORS (`*`) pour permettre la communication avec l'application frontale Angular.

> 📸 **Capture 02** : *Accès centralisé et routage unifié via la Gateway (`http://localhost:9999`) exposant les microservices sans accès direct à leurs ports internes.*  
![Gateway Unified Routing](docs/screenshots/02-gateway-unified-routing.png)

> 💡 **Comment prendre cette capture :**
> - **Nom du fichier** : `docs/screenshots/02-gateway-unified-routing.png`
> - **URL à ouvrir** : `http://localhost:9999/CUSTOMER-SERVICE/customers`
> - **Action** : Chargez cette URL dans votre navigateur ou via Postman/Thunder Client.
> - **À cadrer** : La barre d'adresse montrant bien le port `9999` et la réponse JSON des clients retournée par la Gateway.

---

#### 1.3 Microservice Customer (Gestion des Clients)

- Module Spring Boot avec Spring Web, Spring Data JPA, H2 Database (`jdbc:h2:mem:customer-db`), Lombok et Actuator sur le port `8056`.
- Initialisation de données au démarrage via `CommandLineRunner` annoté `@Bean` (Mohamed, Imane, Yassine).
- Documentation interactive OpenAPI Swagger UI.

> 📸 **Capture 03** : *Documentation Swagger UI du Customer Service (`http://localhost:8056/swagger-ui/index.html`) avec exécution de l'endpoint `GET /customers` retournant les clients enregistrés.*  
![Customer Service Swagger](docs/screenshots/03-customer-service-swagger.png)

> 💡 **Comment prendre cette capture :**
> - **Nom du fichier** : `docs/screenshots/03-customer-service-swagger.png`
> - **URL à ouvrir** : `http://localhost:8056/swagger-ui/index.html`
> - **Action** : Déroulez l'opération `GET /customers`, cliquez sur **"Try it out"** puis **"Execute"**.
> - **À cadrer** : Le bloc vert de l'opération Swagger UI avec la réponse `Server response: 200` et la liste JSON des clients (Mohamed, Imane, Yassine).

---

#### 1.4 Microservice EBank (Gestion des Comptes Bancaires)

- Module Spring Boot sur le port `8057` gérant les entités `BankAccount` (types `CURRENT-ACCOUNT` et `SAVING-ACCOUNT`).
- Entité `BankAccount` enrichie par un champ `Customer` annoté `@Transient` (non persisté, alimenté dynamiquement).
- Génération aléatoire de comptes de test avec CommandLineRunner.

> 📸 **Capture 04** : *Documentation Swagger UI du service EBank (`http://localhost:8057/swagger-ui/index.html`) listant les comptes bancaires avec leurs soldes et devises.*  
![EBank Service Swagger](docs/screenshots/04-ebank-service-swagger.png)

> 💡 **Comment prendre cette capture :**
> - **Nom du fichier** : `docs/screenshots/04-ebank-service-swagger.png`
> - **URL à ouvrir** : `http://localhost:8057/swagger-ui/index.html`
> - **Action** : Déroulez l'opération `GET /accounts`, cliquez sur **"Try it out"** puis **"Execute"**.
> - **À cadrer** : L'interface Swagger UI avec la réponse `200` détaillant les comptes bancaires, soldes, types (`SAVING-ACCOUNT`, `CURRENT-ACCOUNT`) et devises.

---
---

# Partie 2 : Communication Inter-Services & Tolérance aux Pannes

Objectifs de cette partie :
- Permettre à `ebank-service` de récupérer les informations d'un client hébergé dans `customer-service` sans dépendance de couplage fort.
- Sécuriser les appels distribués en cas de panne d'un microservice tiers grâce au pattern Circuit Breaker.

---

#### 2.1 Communication Déclarative avec OpenFeign

- Création du client Feign déclaratif `CustomerRestClient` annoté `@FeignClient(name = "customer-service")`.
- Injection du client dans `EbankService` pour composer à la volée le compte avec son client titulaire.
- Activation via `@EnableFeignClients` dans la classe principale de l'application.

> 📸 **Capture 05** : *Requête `GET /accounts/{id}` montrant la composition automatique et transparente de l'objet `Customer` au sein du compte bancaire via OpenFeign.*  
![OpenFeign Customer Aggregation](docs/screenshots/05-openfeign-customer-aggregation.png)

> 💡 **Comment prendre cette capture :**
> - **Nom du fichier** : `docs/screenshots/05-openfeign-customer-aggregation.png`
> - **URL à ouvrir** : `http://localhost:8057/accounts` ou `http://localhost:8057/accounts/{id}`
> - **Action** : Interrogez un compte spécifique dans votre navigateur ou via Postman.
> - **À cadrer** : La réponse JSON en mettant en évidence l'attribut imbriqué `"customer": { "id": 1, "name": "Mohamed", "email": "Mohamed@gmail.com" }` agrégé via OpenFeign.

---

#### 2.2 Tolérance aux Pannes avec Resilience4j Circuit Breaker

- Intégration de la dépendance Resilience4j dans `ebank-service`.
- Annotation `@CircuitBreaker(name = "customerService", fallbackMethod = "getDefaultCustomer")` sur les méthodes interrogeant le service client.
- Implémentation d'une méthode de repli (*Fallback*) renvoyant un client par défaut (`Default Customer`, `default@email.com`) si `customer-service` ne répond pas.

> 📸 **Capture 06** : *Preuve de résilience : suite à l'arrêt forcé de `customer-service`, le disjoncteur Resilience4j intercepte la défaillance et renvoie le client par défaut sans faire échouer la requête.*  
![Resilience4j Circuit Breaker Fallback](docs/screenshots/06-resilience4j-circuit-breaker.png)

> 💡 **Comment prendre cette capture :**
> - **Nom du fichier** : `docs/screenshots/06-resilience4j-circuit-breaker.png`
> - **URL à ouvrir** : `http://localhost:8057/accounts`
> - **Action** : Arrêtez temporairement `customer-service` (`fuser -k 8056/tcp`), puis rechargez la requête sur les comptes.
> - **À cadrer** : La réponse JSON qui renvoie le fallback de secours sans erreur 500 : `"customer": { "name": "Default Customer", "email": "default@email.com" }`.

---
---

# Partie 3 : Agent IA avec Spring AI, Protocole MCP, Telegram & Discord

Objectifs de cette partie :
- Développer un agent conversationnel bancaire intelligent basé sur **Spring AI** et le modèle **Google Gemini 3.5 Flash-Lite**.
- Exposer les fonctionnalités métier des microservices en tant qu'outils consommables par le LLM via le **Model Context Protocol (MCP)**.
- Mettre en place un prompt système restrictif pour garantir la conformité métier (Guardrail).
- Connecter l'agent intelligent à des canaux externes : bots **Telegram** et **Discord**.

---

#### 3.1 Invocation d'Outils Métier via le Protocole MCP

- Déclaration d'outils avec l'annotation `@McpTool` sur les services métier (`getAllBankAccounts`, `getBankAccountById`, `getCustomerById`, `saveCustomer`).
- Configuration du serveur MCP en mode `streamable` HTTP sur les microservices.
- Configuration du client MCP dans `ebank-bot` (port `8058`) avec `ToolCallbackProvider` permettant au LLM d'appeler les outils de manière autonome pour répondre aux requêtes utilisateur.

> 📸 **Capture 07** : *L'agent IA analyse la requête utilisateur en langage naturel, identifie l'outil MCP adapté (`getAllBankAccounts` ou `getCustomerById`) et restitue une réponse bancaire personnalisée.*  
![Spring AI MCP Tools Execution](docs/screenshots/07-spring-ai-mcp-tools.png)

> 💡 **Comment prendre cette capture :**
> - **Nom du fichier** : `docs/screenshots/07-spring-ai-mcp-tools.png`
> - **URL à ouvrir** : `http://localhost:4200/bot` (ou tunnel Cloudflare)
> - **Action** : Posez la question : *"Donne moi la liste des comptes bancaires"* ou *"Donne moi les informations du client 1"*.
> - **À cadrer** : La discussion montrant la question posée et la réponse détaillée générée par l'agent grâce à l'invocation de l'outil MCP.

---

#### 3.2 Garde-Fou Métier (System Prompt Enforcement)

- Définition d'un System Message strict limitant l'agent à son rôle d'assistant bancaire d'entreprise.
- Obligation de refuser poliment toute demande sans lien avec les comptes, clients ou opérations financières.

> 📸 **Capture 08** : *Test d'une question hors périmètre (ex: météo, géographie, sport) démontrant le rejet cadré et professionnel de l'agent conformément au prompt système.*  
![Spring AI System Prompt Guardrail](docs/screenshots/08-spring-ai-guardrail-refusal.png)

> 💡 **Comment prendre cette capture :**
> - **Nom du fichier** : `docs/screenshots/08-spring-ai-guardrail-refusal.png`
> - **URL à ouvrir** : `http://localhost:4200/bot` (ou tunnel Cloudflare)
> - **Action** : Posez une question hors domaine financier, ex : *"Quel temps fait-il à Paris aujourd'hui ?"*.
> - **À cadrer** : La réponse de l'IA refusant courtoisement de répondre et rappelant ses consignes strictes d'agent bancaire.

---

#### 3.3 Intégration Bot Telegram

- Implémentation de `TelegramBot` héritant de `TelegramLongPollingBot` dans `ebank-bot`.
- Connexion avec l'API Telegram (`@EbankBotarm`) et délégation des messages à `EbankAIAgent`.

> 📸 **Capture 09** : *Interaction en temps réel avec l'assistant bancaire intelligent directement au sein de l'application Telegram.*  
![Telegram Bot Banking](docs/screenshots/09-telegram-bot-banking.png)

> 💡 **Comment prendre cette capture :**
> - **Nom du fichier** : `docs/screenshots/09-telegram-bot-banking.png`
> - **Application** : Telegram (sur PC Desktop, Web ou smartphone).
> - **Action** : Ouvrez la conversation avec votre bot (ex: `@EbankBotarm`), envoyez `/start` puis *"Quels sont mes comptes bancaires ?"*.
> - **À cadrer** : La fenêtre de chat Telegram montrant le nom du bot en en-tête et les bulles d'échange avec la réponse du LLM.

---

#### 3.4 Intégration Bot Discord

- Implémentation de `DiscordBot` annoté `@DiscordController` avec écoute des messages via `@DiscordMapping`.
- Réponse instantanée aux commandes et mentions des utilisateurs dans un salon Discord.

> 📸 **Capture 10** : *Échange interactif avec le bot bancaire dans un salon dédié sur Discord.*  
![Discord Bot Banking](docs/screenshots/10-discord-bot-banking.png)

> 💡 **Comment prendre cette capture :**
> - **Nom du fichier** : `docs/screenshots/10-discord-bot-banking.png`
> - **Application** : Discord (sur PC Desktop ou Web).
> - **Action** : Dans le serveur Discord où le bot est connecté, tapez une question dans le salon dédié.
> - **À cadrer** : Le salon Discord affichant le message de l'utilisateur, l'avatar du bot avec le badge "BOT" et sa réponse formatée.

---
---

# Partie 4 : Interface Utilisateur Moderne (Angular 19 & Clean Light UI)

Objectifs de cette partie :
- Concevoir une interface web élégante, fluide et prête pour la production en mode clair (*Light Mode First*).
- Adopter l'architecture **Bento Grid** pour la synthèse des indicateurs et la lisibilité des tables.
- Privilégier les actions contextuelles en **modales givrées** (*Frosted Glass*) et **tiroir coulissant** (*Slide-over Drawer*).
- Proposer une expérience IA immersive avec streaming de tokens réactif (WebFlux Flux) et rendu Markdown soigné.

---

#### 4.1 Dashboard Général & Architecture Bento Grid

- En-tête sticky pleine largeur avec branding *SMART E-BANKING*, état de la Gateway, navigation par pilules et profil utilisateur *Yazid ESSOKTANI* (Master SDIA2).
- Grille Bento de 4 cartes métriques en temps réel : Total Comptes, Encours cumulé en `MAD` (police monospace `JetBrains Mono`), répartition Comptes Courants et Comptes Épargne.

> 📸 **Capture 11** : *Page d'accueil de la plateforme avec son en-tête moderne, son profil utilisateur et sa grille Bento de métriques financières en direct.*  
![Angular Dashboard Bento Grid](docs/screenshots/11-angular-dashboard-bento-grid.png)

> 💡 **Comment prendre cette capture :**
> - **Nom du fichier** : `docs/screenshots/11-angular-dashboard-bento-grid.png`
> - **URL à ouvrir** : `http://localhost:4200` (ou URL du tunnel Cloudflare)
> - **Action** : Ouvrez la page d'accueil en plein écran (mode clair).
> - **À cadrer** : Le haut de page avec le logo *SMART E-BANKING*, le badge statut Gateway vert, le profil *Yazid ESSOKTANI (Master SDIA2)* et les 4 cartes Bento (Total Comptes, Encours MAD, Courants, Épargne).

---

#### 4.2 Registre des Comptes Bancaires & Actions Rapides

- Tableau moderne encapsulé dans une carte Bento avec typographie soignée et survol de lignes.
- Barre d'outils contextuelle avec filtre instantané par catégorie (*Tous*, *Courant*, *Épargne*) et champ de recherche.
- Identifiants UUID avec bouton de copie rapide dans le presse-papiers et pastilles de solde en `font-mono`.

> 📸 **Capture 12** : *Registre des comptes bancaires avec filtrage dynamique par type, recherche instantanée et copie ergonomique des UUIDs.*  
![Angular Accounts Filters and Actions](docs/screenshots/12-angular-accounts-filters.png)

> 💡 **Comment prendre cette capture :**
> - **Nom du fichier** : `docs/screenshots/12-angular-accounts-filters.png`
> - **URL à ouvrir** : `http://localhost:4200` (ou URL du tunnel Cloudflare)
> - **Action** : Cliquez sur le filtre "Courant" ou "Épargne" et tapez un filtre dans la recherche.
> - **À cadrer** : La table Bento filtrée affichant les lignes de comptes, les pastilles de types et les boutons d'action rapide.

---

#### 4.3 Modale Contextuelle d'Ajout de Compte (*Frosted Glass*)

- Remplacement des formulaires encombrants par une modale centrée avec arrière-plan en flou givré (`backdrop-blur-sm`).
- Saisie du solde initial, du type de compte et de l'ID client avec persistance via EBank-Service.

> 📸 **Capture 13** : *Modale contextuelle "+ Nouveau Compte" en verre dépoli permettant la création immédiate d'un compte sans quitter la page.*  
![Angular New Account Modal](docs/screenshots/13-angular-new-account-modal.png)

> 💡 **Comment prendre cette capture :**
> - **Nom du fichier** : `docs/screenshots/13-angular-new-account-modal.png`
> - **URL à ouvrir** : `http://localhost:4200` (ou URL du tunnel Cloudflare)
> - **Action** : Cliquez sur le bouton bleu **"+ Nouveau Compte"** en haut de la table des comptes.
> - **À cadrer** : La modale givrée ouverte au centre de l'écran avec son flou d'arrière-plan (`backdrop-blur-sm`), les champs et le bouton "Créer le compte".

---

#### 4.4 Répertoire des Clients & Modale Nouveau Client

- Vue dédiée `/clients` avec métriques du microservice client, base H2 et protocole MCP.
- Liste des titulaires avec avatars textuels générés à partir des initiales, emails et bouton d'action contextuel "+ Nouveau Client".

> 📸 **Capture 14** : *Répertoire des clients bancaires avec avatars, coordonnées certifiées et modale contextuelle d'enregistrement.*  
![Angular Clients Directory](docs/screenshots/14-angular-clients-directory.png)

> 💡 **Comment prendre cette capture :**
> - **Nom du fichier** : `docs/screenshots/14-angular-clients-directory.png`
> - **URL à ouvrir** : `http://localhost:4200/clients` (ou cliquez sur "Clients" dans le menu)
> - **Action** : Affichez la page du répertoire des clients.
> - **À cadrer** : La grille Bento des clients avec les avatars circulaires textuels (ex: "MO", "IM", "YA"), les emails et la carte d'indicateurs de persistance.

---

#### 4.5 Tiroir Latéral Coulissant de l'Assistant IA (Slide-over Drawer)

- Bouton d'Action Flottant (FAB) en bas à droite (`fixed bottom-6 right-6`) avec micro-expansion au survol.
- Clic ouvrant un panneau latéral coulissant permettant de converser avec l'agent IA à tout moment sans interrompre la navigation.

> 📸 **Capture 15** : *Tiroir latéral coulissant pour l'assistant IA accessible depuis n'importe quelle vue de l'application via le bouton flottant.*  
![Angular AI Chatbot Drawer](docs/screenshots/15-angular-ai-chatbot-drawer.png)

> 💡 **Comment prendre cette capture :**
> - **Nom du fichier** : `docs/screenshots/15-angular-ai-chatbot-drawer.png`
> - **URL à ouvrir** : `http://localhost:4200` (depuis n'importe quelle vue)
> - **Action** : Cliquez sur le Bouton Flottant (icône étincelle/robot bleue en bas à droite).
> - **À cadrer** : Le panneau latéral coulissant (*Slide-over Drawer*) déployé sur le côté droit de l'écran avec un message de bienvenue ou une conversation amorcée.

---

#### 4.6 Assistant IA en Plein Écran & Streaming Réactif

- Page dédiée `/bot` avec suggestions de requêtes en un clic (*"Donne moi la liste des comptes"*, *"Informations du client 1"*).
- Réception des tokens mot par mot en streaming réactif via l'endpoint `/chatStream` (Server-Sent Events / Flux).
- Restitution formatée avec la librairie `ngx-markdown` pour une lecture limpide des données bancaires.

> 📸 **Capture 16** : *Interface de discussion avec l'assistant IA : saisie par suggestions rapides, streaming progressif en temps réel et rendu Markdown.*  
![Angular AI Chatbot Streaming](docs/screenshots/16-angular-ai-chatbot-streaming.png)

> 💡 **Comment prendre cette capture :**
> - **Nom du fichier** : `docs/screenshots/16-angular-ai-chatbot-streaming.png`
> - **URL à ouvrir** : `http://localhost:4200/bot` (ou cliquez sur "Assistant IA" dans la barre de navigation)
> - **Action** : Cliquez sur une suggestion rapide (ex: *"Donne moi la liste des comptes"*) et laissez l'IA générer la réponse.
> - **À cadrer** : La page complète du bot montrant les pilules de suggestions, la bulle utilisateur et la bulle de réponse de l'IA avec son rendu Markdown riche et ses tableaux.

---

## 🛠️ Guide d'Exécution & Démarrage Rapide

Pour déployer l'intégralité de la plateforme sur votre environnement local :

```bash
# 1. Démarrer le Discovery Service (Eureka)
cd discovery-service && mvn spring-boot:run

# 2. Démarrer Customer Service
cd customer-service && mvn spring-boot:run

# 3. Démarrer EBank Service
cd ebank-service && mvn spring-boot:run

# 4. Démarrer Spring Cloud Gateway
cd gateway-service && mvn spring-boot:run

# 5. Démarrer l'Agent IA & Bots
cd ebank-bot
export GEMINI_API_KEY="votre_cle_gemini"
mvn spring-boot:run

# 6. Démarrer le Frontend Angular Clean Light UI
cd angular-front
npm install
npm start
```

Accédez à l'application web sur **`http://localhost:4200`**.
