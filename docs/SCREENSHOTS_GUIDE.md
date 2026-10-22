# 📸 Guide Stratégique de Capture des Écrans (16 Écrans Maîtres)
### Projet Smart E-Banking Microservices & Spring AI
**Auteur : ESSOKTANI Yazid — Master SDIA2**

Ce guide présente la sélection optimale de **16 captures d'écran ciblées et sémantiques** conçues pour présenter le projet sous son meilleur jour (soutenance de projet, mémoire de fin d'études, portfolio GitHub professionnel).

Plutôt que d'accumuler des dizaines de captures redondantes, cette sélection suit un fil conducteur architectural rigoureux en **5 modules clés**.

---

## 📁 1. Organisation des Fichiers

Toutes les captures doivent être enregistrées dans le dossier dédié :
```text
docs/screenshots/
```
Dès qu'un fichier y est placé avec son nom prévu (ex: `01-eureka-service-registry.png`), il s'affiche automatiquement dans le `README.md`.

### 🛠️ Outils Recommandés sous Linux (Ubuntu)
1. **Raccourci natif GNOME** : `Shift + Impr Écran` (ou `Maj + PrintScreen`) pour sélectionner directement un rectangle propre à la souris.
2. **Utilitaire en ligne de commande** :
   ```bash
   gnome-screenshot -a
   ```
3. **Flameshot** (outil d'annotation et d'encadrement très propre) :
   ```bash
   sudo apt-get install flameshot
   flameshot gui
   ```

> 💡 **Conseil de cadrage** : Cadrez uniquement la zone utile (l'application ou la fenêtre Swagger). Ne capturez pas les favoris ou les onglets personnels de votre navigateur.

---

## 🚀 2. Démarrage des Microservices (Dans l'Ordre)

Ouvrez 6 onglets dans votre terminal et exécutez les commandes ci-dessous :

```bash
# Onglet 1 : Eureka Discovery Server (Port 8761)
cd discovery-service && mvn spring-boot:run

# Onglet 2 : Customer Service (Port 8056)
cd customer-service && mvn spring-boot:run

# Onglet 3 : EBank Service (Port 8057)
cd ebank-service && mvn spring-boot:run

# Onglet 4 : Spring Cloud Gateway (Port 9999)
cd gateway-service && mvn spring-boot:run

# Onglet 5 : EBank Bot & Outils MCP (Port 8058)
cd ebank-bot
export GEMINI_API_KEY="votre_cle_gemini"
# Optionnel si vous testez Discord/Telegram :
export DISCORD_TOKEN="votre_token_discord"
export TELEGRAM_TOKEN="votre_token_telegram"
mvn spring-boot:run

# Onglet 6 : Frontend Angular Clean Light UI (Port 4200)
cd angular-front && npm start
```

---

## 🎯 3. Fiches Détaillées des 16 Captures Maîtresses

---

### Module 1 : Architecture & Discovery (Le Cœur Distribué)

#### 📸 Capture 01 : `01-eureka-service-registry.png`
* **Objectif** : Prouver la découverte dynamique et l'enregistrement de l'ensemble de l'écosystème.
* **URL à ouvrir** : `http://localhost:8761`
* **Action** : Ouvrez le tableau de bord Eureka.
* **Ce qu'il faut cadrer** : La section **"Instances currently registered with Eureka"** avec les services actifs en vert : `CUSTOMER-SERVICE`, `EBANK-SERVICE`, `GATEWAY-SERVICE` et `EBANK-BOT`.
* **Valeur démonstrative** : Démontre la mise en place d'un annuaire de services distribué sans adresses IP figées en dur.

---

#### 📸 Capture 02 : `02-gateway-unified-routing.png`
* **Objectif** : Montrer le point d'entrée unique et le routage réactif sécurisé via la Gateway.
* **URL à ouvrir** : `http://localhost:9999/customers` (ou `http://localhost:9999/accounts`)
* **Action** : Chargez l'URL dans le navigateur ou Postman.
* **Ce qu'il faut cadrer** : La barre d'URL montrant le port `9999` et la réponse JSON renvoyée par le service sous-jacent.
* **Valeur démonstrative** : Démontre le rôle de reverse-proxy de Spring Cloud Gateway masquant les ports réels des microservices.

---

### Module 2 : Microservices Backend & Documentation OpenAPI

#### 📸 Capture 03 : `03-customer-service-swagger.png`
* **Objectif** : Présenter le contrat d'API et la persistance JPA du service client.
* **URL à ouvrir** : `http://localhost:8056/swagger-ui/index.html`
* **Action** : Déroulez l'opération `GET /customers`, cliquez sur **"Try it out"** puis **"Execute"**.
* **Ce qu'il faut cadrer** : L'interface Swagger UI avec la réponse HTTP 200 affichant la liste des clients initialisés par le `CommandLineRunner` (Mohamed, Imane, Yassine).
* **Valeur démonstrative** : Rigueur documentaire avec OpenAPI et validation de la base de données H2.

---

#### 📸 Capture 04 : `04-ebank-service-swagger.png`
* **Objectif** : Présenter la gestion métier des comptes bancaires.
* **URL à ouvrir** : `http://localhost:8057/swagger-ui/index.html`
* **Action** : Déroulez `GET /accounts` > **Try it out** > **Execute**.
* **Ce qu'il faut cadrer** : La liste JSON des comptes avec leurs soldes, types (`CURRENT-ACCOUNT` / `SAVING-ACCOUNT`) et identifiants.
* **Valeur démonstrative** : Gestion de modèles financiers polymorphes et découpage de domaine DDD.

---

### Module 3 : Inter-Communication Feign & Tolérance aux Pannes

#### 📸 Capture 05 : `05-openfeign-customer-aggregation.png`
* **Objectif** : Démontrer l'agrégation de données inter-services sans couplage fort via Spring Cloud OpenFeign.
* **URL à ouvrir** : `http://localhost:8057/accounts/{id}` (remplacez `{id}` par un UUID existant)
* **Action** : Exécutez la requête dans Swagger ou le navigateur.
* **Ce qu'il faut cadrer** : L'objet JSON `BankAccount` retourné contenant le champ imbriqué `customer` complet (nom, email) récupéré dynamiquement depuis `customer-service`.
* **Valeur démonstrative** : Maîtrise des clients HTTP déclaratifs en environnement distribué.

---

#### 📸 Capture 06 : `06-resilience4j-circuit-breaker.png`
* **Objectif** : **La capture la plus impressionnante techniquement** : prouver la résilience de l'application en cas de panne critique.
* **Action à réaliser** :
  1. Arrêtez le terminal de **Customer-Service** (`Ctrl + C`).
  2. Relancez la requête précédente `http://localhost:8057/accounts/{id}`.
* **Ce qu'il faut cadrer** : La réponse JSON qui continue de renvoyer le compte, mais avec le client de secours Fallback : `"name": "Default Customer"`, `"email": "default@email.com"`.
* **Valeur démonstrative** : Preuve formelle de la mise en œuvre du pattern Circuit Breaker (Resilience4j) garantissant le fonctionnement continu de l'application.

---

### Module 4 : Intelligence Artificielle & Protocole MCP

#### 📸 Capture 07 : `07-spring-ai-mcp-tools.png`
* **Objectif** : Montrer l'agent IA exécutant de façon autonome un outil MCP exposé par les microservices.
* **URL / Commande** : Dans le navigateur ou Postman :
  `http://localhost:8058/chat?query=Donne moi la liste des comptes bancaires`
* **Action** : Envoyez la requête à l'agent.
* **Ce qu'il faut cadrer** : La réponse générée par l'agent IA (Google Gemini 3.5) qui a automatiquement déclenché l'outil MCP `getAllBankAccounts` et synthétisé la liste des comptes.
* **Valeur démonstrative** : Maîtrise des architectures d'agents autonomes et du protocole d'avenir MCP (Model Context Protocol).

---

#### 📸 Capture 08 : `08-spring-ai-guardrail-refusal.png`
* **Objectif** : Démontrer la sécurité et le respect des règles métier imposées à l'agent conversationnel.
* **URL / Commande** :
  `http://localhost:8058/chat?query=Quelle est la capitale de l'Australie ?`
* **Action** : Posez une question délibérément hors sujet.
* **Ce qu'il faut cadrer** : La réponse polie de l'agent expliquant qu'il est exclusivement dédié aux opérations bancaires et refuse de traiter la question hors contexte.
* **Valeur démonstrative** : Application rigoureuse de prompt engineering, de confinement contextuel et de sécurité des LLMs en entreprise.

---

#### 📸 Capture 09 : `09-telegram-bot-banking.png`
* **Objectif** : Démontrer l'approche omnicanale avec l'assistant déployé sur Telegram.
* **Action** : Ouvrez Telegram, lancez une conversation avec votre bot (`@EbankBotarm`) et posez une question sur vos comptes.
* **Ce qu'il faut cadrer** : La bulle de message Telegram avec la réponse instantanée du bot bancaire.
* **Valeur démonstrative** : Capacité d'intégrer des services backend avec des messageries mobiles grand public.

---

#### 📸 Capture 10 : `10-discord-bot-banking.png`
* **Objectif** : Présenter l'intégration communautaire de l'assistant sur Discord.
* **Action** : Dans un salon Discord où le bot est connecté, envoyez une commande ou mentionnez-le.
* **Ce qu'il faut cadrer** : Le salon Discord montrant la question et la réponse de l'agent.
* **Valeur démonstrative** : Architecture multi-plateformes et écoute réactive d'événements.

---

### Module 5 : Frontend Clean Light UI (Angular 19)

#### 📸 Capture 11 : `11-angular-dashboard-bento-grid.png`
* **Objectif** : **La vitrine principale du projet** : présenter l'interface utilisateur moderne *Clean Light UI*.
* **URL à ouvrir** : `http://localhost:4200`
* **Ce qu'il faut cadrer** : L'écran complet avec l'en-tête sticky pleine largeur (logo *SMART E-BANKING*, onglets pilules, profil *Yazid ESSOKTANI* avec pastille verte active) et les 4 cartes métriques Bento Grid en haut (Total Comptes, Encours en `MAD`, Courant, Épargne).
* **Valeur démonstrative** : Qualité graphique de niveau SaaS, respect du design system Bento Grid et esthétique claire professionnelle.

---

#### 📸 Capture 12 : `12-angular-accounts-filters.png`
* **Objectif** : Montrer l'ergonomie de manipulation des données bancaires.
* **URL** : `http://localhost:4200/accounts`
* **Action** : Cliquez sur le filtre *"Courant"* ou tapez un mot dans la barre de recherche, puis survolez le bouton de copie d'un UUID.
* **Ce qu'il faut cadrer** : Le tableau des comptes filtré, avec les badges de type et le feedback de copie d'UUID.
* **Valeur démonstrative** : Expérience utilisateur réactive, typographie financière rigoureuse en `JetBrains Mono` et micro-interactions.

---

#### 📸 Capture 13 : `13-angular-new-account-modal.png`
* **Objectif** : Montrer le paradigme d'action contextuelle en modale centrée avec flou givré (*Frosted Glass*).
* **Action** : Cliquez sur le bouton **"+ Nouveau Compte"**.
* **Ce qu'il faut cadrer** : La modale ouverte au centre de l'écran avec son arrière-plan estompé en flou (`backdrop-blur-sm`), les champs de saisie du solde, du type et du client ID.
* **Valeur démonstrative** : Ergonomie moderne évitant les rechargements de page ou les formulaires isolés.

---

#### 📸 Capture 14 : `14-angular-clients-directory.png`
* **Objectif** : Présenter la gestion des clients et les avatars textuels.
* **URL** : `http://localhost:4200/clients`
* **Ce qu'il faut cadrer** : La page des clients avec les avatars ronds générés à partir des initiales, les emails et le bouton contextuel "+ Nouveau Client".
* **Valeur démonstrative** : Cohérence visuelle globale et mise en valeur des entités clients.

---

#### 📸 Capture 15 : `15-angular-ai-chatbot-drawer.png`
* **Objectif** : Présenter le tiroir latéral coulissant (*Slide-over Drawer*) accessible depuis n'importe quel écran.
* **Action** : Depuis la page des comptes ou des clients, cliquez sur le bouton flottant (FAB) en bas à droite.
* **Ce qu'il faut cadrer** : Le panneau coulissant ouvert sur le côté droit avec son champ de discussion et ses suggestions de questions, laissant transparaître le tableau en arrière-plan.
* **Valeur démonstrative** : Fluidité d'accès à l'IA en contexte de travail sans rupture de navigation.

---

#### 📸 Capture 16 : `16-angular-ai-chatbot-streaming.png`
* **Objectif** : Présenter l'expérience de chat IA complète avec streaming réactif mot par mot et Markdown.
* **URL** : `http://localhost:4200/bot`
* **Action** : Cliquez sur la suggestion *"Donne moi la liste des comptes bancaires"* et capturez pendant ou juste à la fin de la génération.
* **Ce qu'il faut cadrer** : La bulle de message utilisateur et la réponse de l'assistant mise en forme en Markdown propre avec listes à puces et montants.
* **Valeur démonstrative** : Maîtrise des flux réactifs asynchrones (Server-Sent Events / Flux WebClient) côté Angular.

---

## 📊 4. Script de Contrôle de Vos Captures

Pour savoir en un clin d'œil quelles captures vous avez déjà enregistrées et lesquelles manquent encore, lancez cette commande dans votre terminal :

```bash
python3 -c "
import os

screens = [
  '01-eureka-service-registry.png',
  '02-gateway-unified-routing.png',
  '03-customer-service-swagger.png',
  '04-ebank-service-swagger.png',
  '05-openfeign-customer-aggregation.png',
  '06-resilience4j-circuit-breaker.png',
  '07-spring-ai-mcp-tools.png',
  '08-spring-ai-guardrail-refusal.png',
  '09-telegram-bot-banking.png',
  '10-discord-bot-banking.png',
  '11-angular-dashboard-bento-grid.png',
  '12-angular-accounts-filters.png',
  '13-angular-new-account-modal.png',
  '14-angular-clients-directory.png',
  '15-angular-ai-chatbot-drawer.png',
  '16-angular-ai-chatbot-streaming.png'
]

present = 0
for s in screens:
    path = os.path.join('docs', 'screenshots', s)
    if os.path.exists(path):
        print(f'  ✅ Présente : {s}')
        present += 1
    else:
        print(f'  ❌ Manquante : {s}')

print(f'\nProgression : {present}/{len(screens)} captures enregistrées dans docs/screenshots/')
"
```

Dès qu'une capture est enregistrée, elle apparaît instantanément dans votre documentation !
