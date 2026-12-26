# Captures d’écran — Smart E-Banking

<div align="center">
  <img src="screenshots/21-credit-conseiller-apres.png" alt="Tableau de bord conseiller après acceptation d’une demande de crédit" width="85%" style="border-radius: 8px;" />
  <p><b>Tableau de bord après décision</b></p>
</div>

#### Parcours de crédit

<table width="100%">
  <tr>
    <td width="50%" align="center" valign="top">
      <b>Connexion Keycloak</b><br/><br/>
      <img src="screenshots/17-credit-keycloak.png" alt="Connexion au domaine E-Bank dans Keycloak" width="100%" />
    </td>
    <td width="50%" align="center" valign="top">
      <b>Confirmation dans Angular</b><br/><br/>
      <img src="screenshots/18-credit-angular-confirmation.png" alt="Récapitulatif Angular avant dépôt" width="100%" />
    </td>
  </tr>
  <tr>
    <td width="50%" align="center" valign="top">
      <b>Dépôt dans le simulateur Telegram</b><br/><br/>
      <img src="screenshots/19-credit-telegram-mcp.png" alt="Dépôt confirmé dans le simulateur Telegram relié au vrai bot" width="100%" />
    </td>
    <td width="50%" align="center" valign="top">
      <b>Tableau de bord avant décision</b><br/><br/>
      <img src="screenshots/20-credit-conseiller-avant.png" alt="Tableau de bord filtré avec les deux canaux avant la décision" width="100%" />
    </td>
  </tr>
  <tr>
    <td width="50%" align="center" valign="top">
      <b>Notification dans l’espace client</b><br/><br/>
      <img src="screenshots/22-credit-client-notification.png" alt="Demandes des deux canaux et notification unique après reprise et rejeu" width="100%" />
    </td>
    <td width="50%" align="center" valign="top">
      <b>Suivi dans le simulateur Telegram</b><br/><br/>
      <img src="screenshots/23-credit-telegram-suivi.png" alt="Suivi de la demande acceptée depuis le simulateur Telegram" width="100%" />
    </td>
  </tr>
</table>

#### Services bancaires

<table width="100%">
  <tr>
    <td width="50%" align="center" valign="top">
      <b>Registre Eureka</b><br/><br/>
      <img src="screenshots/01-eureka-service-registry.png" alt="Instances enregistrées dans Eureka" width="100%" />
    </td>
    <td width="50%" align="center" valign="top">
      <b>Routage via la passerelle</b><br/><br/>
      <img src="screenshots/02-gateway-unified-routing.png" alt="Liste des clients via le port de la passerelle" width="100%" />
    </td>
  </tr>
  <tr>
    <td width="50%" align="center" valign="top">
      <b>Swagger du service clients</b><br/><br/>
      <img src="screenshots/03-customer-service-swagger.png" alt="Réponse de l’API clients dans Swagger UI" width="100%" />
    </td>
    <td width="50%" align="center" valign="top">
      <b>Swagger du service de comptes</b><br/><br/>
      <img src="screenshots/04-ebank-service-swagger.png" alt="Réponse de l’API comptes dans Swagger UI" width="100%" />
    </td>
  </tr>
  <tr>
    <td width="50%" align="center" valign="top">
      <b>Réponse de l’API comptes</b><br/><br/>
      <img src="screenshots/05-openfeign-customer-aggregation.png" alt="Liste JSON des comptes et champs de rattachement client" width="100%" />
    </td>
    <td width="50%" align="center" valign="top">
      <b>Consultation pendant le scénario de panne</b><br/><br/>
      <img src="screenshots/06-resilience4j-circuit-breaker.png" alt="Liste JSON des comptes dans le navigateur lors du scénario de panne" width="100%" />
    </td>
  </tr>
</table>

#### Assistant et messageries

<table width="100%">
  <tr>
    <td width="50%" align="center" valign="top">
      <b>Réponse sur les comptes</b><br/><br/>
      <img src="screenshots/07-spring-ai-mcp-tools.png" alt="Réponse de l’assistant bancaire sur les comptes" width="100%" />
    </td>
    <td width="50%" align="center" valign="top">
      <b>Question hors sujet</b><br/><br/>
      <img src="screenshots/08-spring-ai-guardrail-refusal.png" alt="Réponse de l’assistant à une question hors du domaine bancaire" width="100%" />
    </td>
  </tr>
  <tr>
    <td width="50%" align="center" valign="top">
      <b>Bot Telegram</b><br/><br/>
      <img src="screenshots/09-telegram-bot-banking.png" alt="Conversation avec le bot bancaire dans Telegram" width="100%" />
    </td>
    <td width="50%" align="center" valign="top">
      <b>Bot Discord</b><br/><br/>
      <img src="screenshots/10-discord-bot-banking.png" alt="Conversation avec le bot bancaire dans Discord" width="100%" />
    </td>
  </tr>
</table>

#### Interface Angular

<table width="100%">
  <tr>
    <td width="50%" align="center" valign="top">
      <b>Tableau de bord des comptes</b><br/><br/>
      <img src="screenshots/11-angular-dashboard-bento-grid.png" alt="Indicateurs et registre des comptes dans Angular" width="100%" />
    </td>
    <td width="50%" align="center" valign="top">
      <b>Filtrage du registre</b><br/><br/>
      <img src="screenshots/12-angular-accounts-filters.png" alt="Filtre de type dans le registre des comptes" width="100%" />
    </td>
  </tr>
  <tr>
    <td width="50%" align="center" valign="top">
      <b>Formulaire de création de compte</b><br/><br/>
      <img src="screenshots/13-angular-new-account-modal.png" alt="Formulaire de création d’un compte" width="100%" />
    </td>
    <td width="50%" align="center" valign="top">
      <b>Répertoire des clients</b><br/><br/>
      <img src="screenshots/14-angular-clients-directory.png" alt="Répertoire des clients dans Angular" width="100%" />
    </td>
  </tr>
  <tr>
    <td width="50%" align="center" valign="top">
      <b>Tiroir de l’assistant</b><br/><br/>
      <img src="screenshots/15-angular-ai-chatbot-drawer.png" alt="Tiroir latéral de l’assistant bancaire" width="100%" />
    </td>
    <td width="50%" align="center" valign="top">
      <b>Chat en plein écran</b><br/><br/>
      <img src="screenshots/16-angular-ai-chatbot-streaming.png" alt="Conversation bancaire en plein écran" width="100%" />
    </td>
  </tr>
</table>
