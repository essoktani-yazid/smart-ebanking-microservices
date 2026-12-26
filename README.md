<div align="center">
  <!-- En-tête créatif -->
  <img alt="Smart E-Banking" src="https://capsule-render.vercel.app/api?type=waving&color=00B4D8&height=150&section=header&text=SMART%20E-BANKING&fontSize=50&fontAlignY=35&fontColor=ffffff" width="100%"/>

  <!-- Animation texte ciblant "Ce que fait le projet" et "Pourquoi c'est utile" -->
  <img src="https://readme-typing-svg.herokuapp.com?font=JetBrains+Mono&weight=700&size=20&duration=3000&pause=1000&color=00B4D8&center=true&vCenter=true&width=600&lines=Plateforme+bancaire+distribu%C3%A9e;Cr%C3%A9dits+via+Angular+et+Telegram;Assistant+Gemini+%26+outils+MCP" alt="Plateforme bancaire distribuée, crédits via Angular et Telegram, assistant Gemini et outils MCP" />

  <br/>

  <!-- Badges recommandés par GitHub -->
  <p>
    <img src="https://img.shields.io/badge/version-0.0.1--SNAPSHOT-blue?style=for-the-badge" alt="Version 0.0.1-SNAPSHOT">
    <img src="https://img.shields.io/badge/Angular-19-DD0031?style=for-the-badge" alt="Angular 19">
  </p>
</div>

---

<!-- 1. CE QUE FAIT LE PROJET -->
## À propos du projet

**Smart E-Banking** est une plateforme bancaire distribuée développée dans le cadre du Master SDIA2, Systèmes Distribués et Intelligence Artificielle, année universitaire 2026–2027. L’interface Angular permet de consulter les clients et les comptes, de dialoguer avec un assistant bancaire et de déposer une demande de crédit. Les conseillers traitent au même endroit les demandes soumises depuis Angular et Telegram, puis les clients reçoivent la décision dans leur espace.

> [!NOTE]
> Pour une vue détaillée des composants et des flux, consultez la [documentation d’architecture](docs/ARCHITECTURE.md) et la [référence API](docs/API.md).

<!-- APERÇU VISUEL (GIF + CAPTURES D'ÉCRAN) -->
### Aperçu en action

<div align="center">
  <img src="docs/screenshots/21-credit-conseiller-apres.png" alt="Tableau de bord conseiller après acceptation d’une demande de crédit" width="85%" style="border-radius: 8px;" />
  <p><em>Le tableau de bord conseiller réunit les demandes Angular et Telegram et affiche le statut après décision.</em></p>
</div>

<details>
  <summary><b>Voir plus de captures d’écran (Interface, Sécurité &amp; Tests)</b></summary>
  <br/>

  <table width="100%">
    <tr>
      <td width="50%" align="center">
        <b>Authentification OIDC</b><br/><br/>
        <img src="docs/screenshots/17-credit-keycloak.png" alt="Connexion au domaine E-Bank dans Keycloak" width="100%" />
      </td>
      <td width="50%" align="center">
        <b>Confirmation du dépôt depuis Angular</b><br/><br/>
        <img src="docs/screenshots/18-credit-angular-confirmation.png" alt="Récapitulatif du montant et de la durée du crédit avant confirmation" width="100%" />
      </td>
    </tr>
    <tr>
      <td width="50%" align="center">
        <b>Confirmation du dépôt dans Telegram</b><br/><br/>
        <img src="docs/screenshots/19-credit-telegram-mcp.png" alt="Demande confirmée dans le simulateur Telegram connecté au bot" width="100%" />
      </td>
      <td width="50%" align="center">
        <b>Notification de décision</b><br/><br/>
        <img src="docs/screenshots/22-credit-client-notification.png" alt="Les deux demandes et la notification du conseiller dans l’espace client" width="100%" />
      </td>
    </tr>
    <tr>
      <td width="50%" align="center">
        <b>Registre des comptes bancaires</b><br/><br/>
        <img src="docs/screenshots/11-angular-dashboard-bento-grid.png" alt="Registre Angular avec les indicateurs financiers et le tableau des comptes" width="100%" />
      </td>
      <td width="50%" align="center">
        <b>Assistant bancaire en plein écran</b><br/><br/>
        <img src="docs/screenshots/16-angular-ai-chatbot-streaming.png" alt="Réponse de l’assistant bancaire affichée dans la conversation Angular" width="100%" />
      </td>
    </tr>
  </table>
</details>

La [galerie des captures](docs/SCREENSHOTS.md) couvre également la découverte Eureka, le routage, Swagger et les bots. Le [guide crédit](docs/CREDIT.md) détaille les scénarios de dépôt, de décision, de reprise et de rejeu Kafka.

<!-- 2. POURQUOI LE PROJET EST UTILE -->
## Pourquoi utiliser ce projet ?

- **Clients et comptes.** Les services gèrent leurs données séparément. OpenFeign récupère le titulaire d’un compte, avec un profil de repli Resilience4j si l’appel échoue.
- **Assistant bancaire.** Spring AI utilise Gemini et les outils MCP des services clients et comptes. L’interface Angular affiche la réponse au fil de sa réception. Telegram et Discord proposent un accès au même assistant.
- **Traitement du crédit.** Les demandes Angular et Telegram suivent les mêmes règles. Keycloak distingue les rôles client et conseiller, et Kafka transmet les décisions au service de notifications.

### Stack Technique

| Couche | Technologies |
| :--- | :--- |
| **Backend & API** | Java, Spring Boot, Spring Cloud Gateway, Eureka, OpenFeign, Resilience4j |
| **Frontend / UI** | Angular 19, TypeScript, Tailwind CSS, RxJS |
| **Données & IA** | H2, Spring AI, Gemini 3.5 Flash-Lite, Model Context Protocol (MCP) |
| **DevOps & Outils** | Docker Compose, Apache Kafka, Keycloak, Maven, OpenAPI / Swagger |

<!-- 3. COMMENT DÉMARRER -->
## Pour commencer

### Prérequis

- JDK 21 et Maven pour l’environnement de démonstration décrit ici.
- Node.js 22 et npm pour l’interface Angular.
- Docker avec Compose et `curl` pour le lancement local.
- Python 3 pour le simulateur Telegram.

### Installation

1. **Cloner le dépôt**

   ```bash
   git clone https://github.com/essoktani-yazid/smart-ebanking-microservices.git
   cd smart-ebanking-microservices
   ```

2. **Configurer les variables d’environnement**

   | Variable | Usage |
   | :--- | :--- |
   | `GEMINI_API_KEY` | Active les réponses de l’assistant générées par Gemini. |
   | `TELEGRAM_TOKEN` et `TELEGRAM_USERNAME` | Configurent un bot Telegram réel. Le simulateur configure son propre bot de démonstration. |
   | `DISCORD_TOKEN` | Active le bot Discord. |
   | `KEYCLOAK_ISSUER` | Émetteur du domaine `ebank`, par défaut `http://localhost:8181/realms/ebank`. |
   | `CREDIT_BOT_SECRET` | Secret du client technique Keycloak utilisé par le bot pour le crédit. |
   | `KAFKA_BOOTSTRAP_SERVERS` | Accès à Kafka, par défaut `localhost:9092`. |
   | `CREDIT_EVENTS_TOPIC` | Topic de crédit, par défaut `ebank.credit.events.v1`. |
   | `NOTIFICATION_GROUP` | Groupe de consommation, par défaut `ebank-credit-notifications-v1`. |

3. **Démarrer l’application**

   ```bash
   ./scripts/run-credit.sh --telegram-demo
   ```

   Ouvrez [l’espace crédit](http://localhost:4200/credits) et le [simulateur Telegram](http://localhost:8078/). Pour utiliser un bot réel, exportez `TELEGRAM_TOKEN` et `TELEGRAM_USERNAME`, puis lancez le script sans `--telegram-demo`. Les commandes de crédit Telegram utilisent MCP et fonctionnent sans clé Gemini. Avec `--reuse-infra`, le script réutilise Kafka et Keycloak déjà démarrés.

   | Profil | Identifiant | Mot de passe de démonstration |
   | :--- | :--- | :--- |
   | Client | `cliente` | `ClientDemo2026!` |
   | Autre client | `autre-client` | `ClientDemo2026!` |
   | Conseiller | `conseiller` | `ConseilDemo2026!` |

   Ces comptes proviennent de l’[import local Keycloak](infra/keycloak/ebank-realm.json). Le script écrit ses journaux dans `logs/credit/`. Ctrl+C arrête les processus locaux. `docker compose stop` arrête Kafka et Keycloak et conserve leurs volumes.

### Exemple d’utilisation

Une fois l’application démarrée, listez les clients du jeu de données de démonstration via la passerelle.

```bash
curl --fail --silent --show-error \
  http://localhost:9999/CUSTOMER-SERVICE/customers
```

*Pour découvrir les paramètres et les droits des autres routes, consultez la [référence API](docs/API.md).*

#### Parcours de crédit sécurisé

1. Connectez-vous avec `cliente`, saisissez un montant et une durée, puis confirmez le dépôt.
2. Générez un code d’association dans Angular. Dans une conversation Telegram privée, envoyez `/lier CODE`, puis `/credit`. Validez la confirmation affichée par le bot.
3. Connectez-vous avec `conseiller` dans une autre session. Filtrez les demandes par période, sélectionnez une demande et saisissez un motif avant d’accepter ou de refuser.
4. Actualisez les notifications dans l’espace client. Utilisez `/suivi` pour consulter la décision depuis Telegram.

Le [guide de démonstration](docs/CREDIT.md) fournit les contrôles de droits, la reprise du consommateur et le rejeu d’une décision.

#### Vérification locale

```bash
docker compose config --quiet
bash -n scripts/run-credit.sh
bash -n scripts/replay-credit-decision.sh
```

### Structure du projet

```text
.
├── angular-front/         # Interface web Angular
├── discovery-service/    # Registre Eureka
├── gateway-service/      # Passerelle HTTP
├── customer-service/     # Clients et outils MCP
├── ebank-service/        # Comptes bancaires et outils MCP
├── ebank-bot/            # Assistant IA et bots Telegram et Discord
├── credit-service/      # Demandes de crédit, décisions et publication Kafka
├── notification-service/ # Consommation Kafka et notifications de décision
├── infra/keycloak/       # Domaine et comptes de démonstration
├── scripts/              # Lancement local, simulation Telegram et rejeu Kafka
├── docs/                 # Architecture, API, démonstration et captures
└── compose.yaml          # Services Keycloak et Kafka
```

<!-- 4. AIDE & SUPPORT -->
## Aide et Support

- Consultez les guides dans le dossier [`docs/`](docs/).
- Contactez l’auteur via son [portfolio](https://www.essoktani.tech/) ou [LinkedIn](https://www.linkedin.com/in/yazid-essoktani-337549251).

<!-- 5. CONTRIBUTION & AUTEUR -->
## Contribuer

1. Forkez le dépôt.
2. Créez une branche de travail avec `git switch -c feature/ma-contribution`.
3. Commitez les changements et poussez votre branche.
4. Ouvrez une pull request avec les étapes de vérification.

## Auteur

<div align="center">

**Yazid ESSOKTANI**<br/>
*Full-Stack Web & AI Developer*

[![Portfolio](https://img.shields.io/badge/Portfolio-essoktani.tech-00B4D8?style=for-the-badge&logo=google-chrome&logoColor=white)](https://www.essoktani.tech/)
[![LinkedIn](https://img.shields.io/badge/LinkedIn-Yazid_ESSOKTANI-0A66C2?style=for-the-badge&logo=linkedin&logoColor=white)](https://www.linkedin.com/in/yazid-essoktani-337549251)
[![GitHub](https://img.shields.io/badge/GitHub-@essoktani--yazid-181717?style=for-the-badge&logo=github&logoColor=white)](https://github.com/essoktani-yazid)

</div>
