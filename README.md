# La Totale Architectures Micro services Spring Cloud Spring AI MCP Angular
### Auteur : ESSOKTANI Yazid
### Master : SDIA2
### Module : Systèmes distribués
### Année universitaire : 2026/2027

> 📖 **Guide pratique des captures d'écran** : Consultez les instructions pas à pas pour reproduire et capturer chaque écran dans [docs/SCREENSHOTS_GUIDE.md](docs/SCREENSHOTS_GUIDE.md).

---

# Partie 1 : Micro-services Backend (Customer, EBank, Gateway, Discovery, OpenFeign, Resilience4J)

Objectifs de cette partie :
- Développer le service Customer-Service
- Développer le service EBank-Service
- Communication entre les deux services avec OpenFeign
- Fault Tolerance avec Circuit Breaker : Resilience4J
- Développer la gateway
- Développer le Discovery Service
- Tester les services Backend avec un client REST : Postman et Swagger-UI

---

#### 1.1 Création du customer Service

- Création du service Customer : un module SpringBoot avec les dépendances suivantes : SpringWeb, SpringDataJpa, H2 Database, Lombok, Eureka pour discovery, ConfigClient pour configuration, actuator pour le monitoring des micro services, MCP pour le chatbot
- Création des packages : Entites, Repository, Service, Controller
- Initialisation d'un client via CommandLineRunner annoté @Bean et exposer l'application via le port 8056 avec l'ajout de la documentation swagger.

<!-- SCREENSHOTS: 1.1 Customer Service -->
> 📸 **Capture 01 (`img.png`)** : *Documentation Swagger UI du Customer Service (`http://localhost:8056/swagger-ui/index.html`)*  
![Customer Service Swagger UI](img.png)

> 📸 **Capture 02 (`img_1.png`)** : *Endpoint `GET /customers` retournant la liste JSON des clients initialisés*  
![Customer Service GET /customers](img_1.png)

> 📸 **Capture 03 (`img_2.png`)** : *Endpoint `GET /customers/1` affichant les détails d'un client spécifique*  
![Customer Service GET /customers/1](img_2.png)

---

#### 1.2 Création du ebank Service

- Création du service Ebank : un module SpringBoot avec les dépendances suivantes : SpringWeb, SpringDataJpa, H2 Database, Lombok, Eureka pour discovery, ConfigClient pour configuration, actuator pour le monitoring des micro services, MCP pour le chatbot
- Création des packages : Entites, Repository, Service, Controller, Model pour contenir les informations du customer qui seront ajoutées dans l'entité BankAccount annotée @Transient
- Initialisation des comptes via CommandLineRunner annoté @Bean et exposer l'application via le port 8057 avec l'ajout de la documentation swagger.

<!-- SCREENSHOTS: 1.2 EBank Service -->
> 📸 **Capture 04 (`img_3.png`)** : *Documentation Swagger UI du EBank Service (`http://localhost:8057/swagger-ui/index.html`)*  
![EBank Service Swagger UI](img_3.png)

> 📸 **Capture 05 (`img_4.png`)** : *Endpoint `GET /accounts` listant l'ensemble des comptes bancaires*  
![EBank Service GET /accounts](img_4.png)

> 📸 **Capture 06 (`img_5.png`)** : *Endpoint `GET /accounts/{id}` affichant le détail d'un compte avec son solde et son type*  
![EBank Service GET /accounts/{id}](img_5.png)

---

#### 1.3 Création du gateway Service

- Création du service gateway : un module SpringBoot avec les dépendances suivantes : Eureka pour discovery, actuator pour le monitoring des micro services, ReactiveGateway
- Création du fichier application.yml avec un routage statique des routes du customer service et ebank service

<!-- SCREENSHOT: 1.3 Gateway Service -->
> 📸 **Capture 07 (`img_6.png`)** : *Accès aux microservices via la Gateway (`http://localhost:9999/customers` / `/accounts`)*  
![Gateway Service Routes](img_6.png)

---

#### 1.4 Création du discovery Service

- Création du service discovery : un module SpringBoot avec les dépendances suivantes : Eureka pour discovery, actuator pour le monitoring des micro services
- Ajouter l'annotation @EnableEurekaServer
- Dans le fichier application.properties, configurer register-with-eureka et fetch-registry à false pour dire au discovery server de ne pas s'enregistrer sur lui-même
- Tester la connexion

<!-- SCREENSHOT: 1.4 Discovery Service -->
> 📸 **Capture 08 (`img_7.png`)** : *Tableau de bord Eureka Discovery Server (`http://localhost:8761`) listant les instances actives*  
![Eureka Discovery Dashboard](img_7.png)

---

#### 1.5 Utilisation de OpenFeign pour la communication entre services

- Configurer le routage dynamique : en créant une méthode annotée @Bean de type DiscoveryClientRouteDefinitionLocator dans ebank-serviceApplication
- Ajouter la dépendance OpenFeign
- Ajouter le package Feign dans le micro service contenant l'interface CustomerRestClient avec l'annotation @FeignClient contenant le nom du customer-service pour le trouver à l'aide du discovery service
- Dans la couche service on injecte le CustomerRestClient et on l'utilise pour accéder aux informations du customer
- Dans ebank-serviceApplication on ajoute l'annotation @EnableFeignClients
- Tester l'accès au ebank service d'après le discovery et accéder aux customers

<!-- SCREENSHOTS: 1.5 OpenFeign Inter-service -->
> 📸 **Capture 09 (`img_8.png`)** : *Appel `GET /accounts/{id}` avec injection transparente des données Customer via OpenFeign*  
![OpenFeign Account Details](img_8.png)

> 📸 **Capture 10 (`img_9.png`)** : *Accès au compte enrichi par OpenFeign à travers la Gateway (`http://localhost:9999`)*  
![OpenFeign via Gateway](img_9.png)

---

#### 1.6 Utilisation de Resilience4j pour résoudre les pannes (Fault Tolerance)

- Ajouter la dépendance Resilience4j
- Dans le package Feign, dans les interfaces Rest on ajoute l'annotation @CircuitBreaker avec une méthode Fallback qui affiche un client par défaut

<!-- SCREENSHOT: 1.6 Resilience4j Fault Tolerance -->
> 📸 **Capture 11 (`img_10.png`)** : *Déclenchement du fallback CircuitBreaker (Resilience4j) suite à l'arrêt de Customer Service*  
![Resilience4j CircuitBreaker Fallback](img_10.png)

---

#### 1.7 Test des services Backend

- Les services backend ont été testés avec Swagger-UI (documentation exposée sur les ports 8056 et 8057) et avec un client REST (Postman), en passant aussi par la gateway et le discovery service (voir les captures des sections précédentes)

---
---

# Partie 2 : Agent AI avec Spring AI, MCP, Telegram et Discord

Objectifs de cette partie :
- Développer l'Agent AI basé sur Spring AI
- Exposer les fonctionnalités des micro-services via MCP
- Tester les micro-services via MCP Client
- Connecter le chatbot avec les micro-services avec MCP
- Tester le chatbot avec un client REST
- Tester le chatbot avec un client Telegram
- Tester le chatbot avec un client Discord

---

#### 2.1 Configurer le service chatbot (Agent AI basé sur Spring AI)

- Créer un service chatbot avec les dépendances : SpringWeb, OpenAI, EurekaDiscoveryClient, ConfigClient, SpringBoot actuator, Swagger
- Configurer l'api key et le port 8058
- Créer un package Controller avec une classe @RestController contenant un ChatClient

---

#### 2.2 Test du chatbot avec un client REST

- Tester avec un query=Bonjour

<!-- SCREENSHOTS: 2.2 Chatbot REST Test -->
> 📸 **Capture 12 (`img_11.png`)** : *Requête REST `GET /chat?query=Bonjour` envoyée au microservice ebank-bot (Port 8058)*  
![Chatbot REST Query Bonjour](img_11.png)

> 📸 **Capture 13 (`img_12.png`)** : *Réponse générée par le modèle LLM Spring AI dans Swagger UI*  
![Chatbot REST Response Swagger](img_12.png)

> 📸 **Capture 14 (`img_13.png`)** : *Format JSON / texte brut de la réponse générative de bienvenue*  
![Chatbot REST Response Detail](img_13.png)

---

#### 2.3 Exposition des micro-services via MCP et connexion avec le chatbot

- Utiliser le MCP pour la connexion : ajouter la dépendance Mcp Server dans les microservices en exposant les méthodes dans le service avec @MCPTool en décrivant les tools pour le LLM et configurer le mcp avec la méthode streamable qui permet la connexion bidirectionnelle
- Ajouter la dépendance MCP client dans le micro service du chatbot et configurer en spécifiant les liens pour que le service se connecte aux serveurs mcp
- Ajouter le ToolCallbackProvider et tester

<!-- SCREENSHOTS: 2.3 MCP Tool Calls -->
> 📸 **Capture 15 (`img_14.png`)** : *Prompt demandant la liste des comptes nécessitant l'appel d'outil MCP*  
![MCP Query Accounts](img_14.png)

> 📸 **Capture 16 (`img_15.png`)** : *Exécution de l'outil MCP `getAllBankAccounts` et restitution synthétique*  
![MCP Tool Execution Accounts](img_15.png)

> 📸 **Capture 17 (`img_16.png`)** : *Prompt demandant les informations d'un client par son identifiant*  
![MCP Query Customer By Id](img_16.png)

> 📸 **Capture 18 (`img_17.png`)** : *Exécution de l'outil MCP `getCustomerById` et intégration dans la réponse*  
![MCP Tool Execution Customer](img_17.png)

- Ajouter un System message pour limiter le contexte de réponse pour l'agent

<!-- SCREENSHOTS: 2.3 System Prompt & Context Restrictions -->
> 📸 **Capture 19 (`img_18.png`)** : *Configuration et vérification du System Message limitant le périmètre au domaine bancaire*  
![System Message Verification](img_18.png)

> 📸 **Capture 20 (`img_19.png`)** : *Demande de consultation de solde avec validation du prompt système*  
![Chatbot Balance Consultation](img_19.png)

> 📸 **Capture 21 (`img_20.png`)** : *Requête ciblant un compte précis pour vérification des contraintes*  
![Chatbot Specific Account Query](img_20.png)

> 📸 **Capture 22 (`img_21.png`)** : *Exécution de l'outil MCP `getBankAccountById` avec validation contextuelle*  
![MCP Tool Execution Account By Id](img_21.png)

> 📸 **Capture 23 (`img_22.png`)** : *Test d'une question hors périmètre (ex: météo, actualités, sport)*  
![Out-of-Scope Query Test](img_22.png)

> 📸 **Capture 24 (`img_23.png`)** : *Refus poli et cadré de l'agent conformément aux directives du System Message*  
![System Message Scope Refusal](img_23.png)

---

#### 2.4 Configurer la connexion avec Telegram

- Ajouter la dépendance du telegram dans le microservice ai agent
- Créer un package telegram dont on ajoutera une classe TelegramBot annotée @Component, Injecter le EbankAIAgent et hériter de TelegramLongPollingBot et utiliser le TelegramBotsApi
- Désactiver la création du Bean de Jersey par Eureka
- Tester

<!-- SCREENSHOT: 2.4 Telegram Bot -->
> 📸 **Capture 25 (`img_25.png`)** : *Session de discussion interactive avec le bot bancaire sur Telegram*  
![Telegram Bot Interactive Chat](img_25.png)

---

#### 2.5 Configurer la connexion avec Discord

- Ajouter la dépendance du discord dans le microservice ai agent
- Créer un package discord dont on ajoutera une classe DiscordBot annotée @DiscordController, Injecter le EbankAIAgent et ajouter une méthode de connexion avec @DiscordMapping
- Tester

<!-- SCREENSHOT: 2.5 Discord Bot -->
> 📸 **Capture 26 (`img_24.png`)** : *Interaction avec le bot Discord dans un canal de discussion dédié*  
![Discord Bot Interactive Chat](img_24.png)

---
---

# Partie 3 : Front-end Angular

Objectifs de cette partie :
- Créer le projet Angular et afficher la liste des comptes via la gateway
- Gérer le loading (service + intercepteur + spinner)
- Intégrer le chatbot dans le front avec affichage en streaming

---

#### 3.1 Ajouter un Front Angular

- Création du projet Angular avec bootstrap et intégrer les dépendances dans style.css
- Ajout d'une navbar d'après bootstrap avec <router-outlet> à la fin
- Création du component accounts et configurer sa route dans app.routes
- Vérification du fonctionnement du backend :

<!-- SCREENSHOTS: 3.1 Angular Frontend Setup -->
> 📸 **Capture 27 (`img_26.png`)** : *Lancement du serveur de développement Angular (`ng serve`) et confirmation des routes*  
![Angular Dev Server Running](img_26.png)

> 📸 **Capture 28 (`img_27.png`)** : *Page d'accueil Angular avec barre de navigation Bootstrap et router-outlet*  
![Angular Navbar and Layout](img_27.png)

- Injection de l'HttpClient dans le fichier .ts et récupérer la liste des comptes via la gateway 9999, en faisant le subscribe dans le fichier html
- Résolution du problème du CrossOrigin dans la gateway dans le fichier properties.yml
- Création du folder model pour l'ajout des interfaces Accounts et AccountListState dans le fichier accounts.ts
- Test

<!-- SCREENSHOT: 3.1 Angular Accounts Table -->
> 📸 **Capture 29 (`img_28.png`)** : *Composant Accounts affichant la liste des comptes bancaires récupérés via la Gateway*  
![Angular Accounts List Table](img_28.png)

---

#### 3.2 Gestion du loading

- Génération d'un service loading pour centraliser cette étape entre les composants en utilisant un signal<boolean> on ajoute deux méthodes : isLoading et setLoading.
- Utiliser le service loading dans un intercepteur. Pour qu'à chaque fois qu'on envoie une requête elle passe via l'intercepteur.
- Déclaration du service loading dans les fichiers typescript des composants. Ensuite l'affichage du spinner dans le fichier html en utilisant ce service.

<!-- SCREENSHOT: 3.2 Loading Management -->
> 📸 **Capture 30 (`img_29.png`)** : *Affichage du spinner de chargement centralisé géré par `LoadingService` et l'intercepteur HTTP*  
![Angular Loading Spinner](img_29.png)

---

#### 3.3 Intégration du chatbot dans Angular (avec streaming)

- Génération d'un composant chatbot, et affichage des résultats des requêtes avec la dépendance Markdown et l'intercepteur du loading.
- Utilisation du streaming pour l'affichage des réponses en ajoutant dans le controller au backend du ebank-bot un autre endpoint chatStream qui retournera un Flux.
- Utilisation du Stream chat dans le front Angular.

<!-- SCREENSHOTS: 3.3 Angular Chatbot Streaming -->
> 📸 **Capture 31 (`img_30.png`)** : *Interface utilisateur du Chatbot Angular (`/bot`) avec champ de saisie*  
![Angular Chatbot UI Layout](img_30.png)

> 📸 **Capture 32 (`img_31.png`)** : *Envoi d'une question bancaire depuis le frontend Angular*  
![Angular Chatbot Prompt Input](img_31.png)

> 📸 **Capture 33 (`img_32.png`)** : *Réception réactive et progressive des tokens de réponse en streaming (Flux WebClient)*  
![Angular Chatbot Real-time Streaming](img_32.png)

> 📸 **Capture 34 (`img_33.png`)** : *Rendu final Markdown soigné avec mise en forme des informations bancaires*  
![Angular Chatbot Markdown Rendered Response](img_33.png)
