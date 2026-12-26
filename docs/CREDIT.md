# Parcours de crédit E-Bank

La configuration de lancement, les paramètres Kafka et les comptes fictifs figurent dans le [README](../README.md#parcours-de-crédit-sécurisé).

## Architecture

```mermaid
flowchart LR
    U["Client et conseiller"] --> A["Angular"]
    A <-->|"Connexion OIDC · code + PKCE"| K["Keycloak"]
    A -->|"API crédit · jeton OAuth 2.0"| G["API Gateway"]
    A -->|"API notifications · jeton OAuth 2.0"| G
    G --> C["Service de crédit · Spring Security"]
    G --> N["Service de notifications · Spring Security"]
    U -->|"Conversation privée · code d’association"| T["Telegram"]
    T -->|"Bot API · identité de l’expéditeur"| B["Bot E-Bank"]
    B <-->|"Client credentials"| K
    B -->|"MCP HTTP · association, dépôt confirmé et suivi"| C
    K -.->|"Clés de signature et émetteur"| C
    K -.->|"Clés de signature et émetteur"| N
    C -->|"Demandes, associations et événements à publier"| CD[("H2 crédit")]
    CD -->|"Relais après commit"| P["Kafka · ebank.credit.events.v1"]
    P -->|"Événements DECIDED"| N
    N -->|"Un enregistrement par eventId"| ND[("H2 notifications")]
```

Les demandes des deux canaux passent par la même validation métier. Le montant doit être positif et comporter jusqu’à deux décimales. La durée est comprise entre 1 et 360 mois. Le service identifie le client Angular par le sujet du jeton Keycloak. Pour Telegram, il retrouve ce même sujet par l’identifiant numérique de l’expéditeur lié dans Angular. Le code d’association à usage unique expire après cinq minutes. Le brouillon Telegram expire après dix minutes. Seule sa confirmation exacte déclenche le dépôt MCP.

Une décision exige un motif de 1 à 500 caractères. Seule une demande en attente peut changer d’état. Le filtre conseiller porte sur la date de dépôt, avec les deux bornes incluses en UTC. Le délai moyen ne compte que les demandes traitées sur cette période.

La demande et l’événement sont enregistrés dans la même transaction H2. Le relais publie ensuite l’événement Kafka et retire l’entrée de la file après acquittement. Le service de notifications acquitte les événements par message et déduplique les décisions avec une clé primaire `event_id`. Un rejeu conserve l’identifiant d’événement original.

## Démonstration

### Déposer depuis Angular

1. Ouvrir [l’espace crédit](http://localhost:4200/credits), cliquer sur **Se connecter** et utiliser `cliente`.
2. Saisir 18 000 MAD et 24 mois, puis cliquer sur **Vérifier la demande** et **Confirmer le dépôt**.
3. Relever la référence et vérifier le statut **En attente** dans **Mes demandes**.

![Connexion au domaine E-Bank dans Keycloak](screenshots/17-credit-keycloak.png)

![Récapitulatif Angular avant dépôt](screenshots/18-credit-angular-confirmation.png)

### Associer Telegram et déposer

1. Dans la section **Telegram** d’Angular, générer un code. Envoyer la commande `/lier CODE` dans la conversation privée avec le bot ou dans le [simulateur local](http://localhost:8078/) avec le compte Telegram fictif de Nadia. Actualiser Angular pour voir l’association.
2. Envoyer `/credit`, puis répondre avec le montant et la durée. Laisser le brouillon sans confirmation, actualiser Angular et vérifier que le nombre de demandes reste à un. Envoyer `/annuler`.
3. Envoyer `/credit` à nouveau, saisir 32 000 MAD et 36 mois, puis recopier la commande `CONFIRMER …` du récapitulatif. Le bot affiche la référence. Actualiser Angular pour retrouver les deux demandes du même client.

![Dépôt confirmé dans le simulateur Telegram relié au vrai bot](screenshots/19-credit-telegram-mcp.png)

### Traiter et contrôler les droits

1. Ouvrir une autre session de navigateur et se connecter avec `conseiller`. Les demandes Angular et Telegram figurent dans la même liste. Filtrer sur leur date de dépôt, puis sur une période vide pour contrôler les compteurs.
2. Arrêter le consommateur de notifications avant de traiter la demande Telegram, comme indiqué à la section suivante.
3. Cliquer sur **Traiter** sur la ligne Telegram. Saisir un motif et choisir **Accepter**. Vérifier le passage de deux demandes en attente à une en attente et une acceptée, puis l’apparition du délai moyen. Actualiser l’espace client et vérifier le statut et le motif.
4. Depuis l’onglet Réseau du navigateur, récupérer localement le jeton Bearer d’une requête crédit pour chaque compte de test. Utiliser le jeton du compte indiqué et la référence Telegram dans les appels ci-dessous.

| Compte | Appel via `http://localhost:9999` | Résultat attendu |
| --- | --- | --- |
| Sans jeton | `GET /api/credits` | 401 |
| `autre-client` | `GET /api/credits/{reference}` | 404 |
| `autre-client` | `GET /api/notifications` | Liste vide |
| `cliente` | `GET /api/credits/advisor/dashboard` | 403 |
| `cliente` | `POST /api/credits/advisor/{reference}/decision` | 403 |
| `conseiller` | Deuxième `POST /api/credits/advisor/{reference}/decision` | 409 |

Pour un appel de décision, utiliser le type `application/json` et un corps comme `{"status":"REFUSED","reason":"Capacité de remboursement insuffisante"}`. Les états techniques sont `PENDING`, `ACCEPTED` et `REFUSED`.

![Tableau de bord filtré avec les deux canaux avant la décision](screenshots/20-credit-conseiller-avant.png)

![Compteurs et statut après la décision du conseiller](screenshots/21-credit-conseiller-apres.png)

### Reprendre et rejouer une notification

1. Depuis la racine, arrêter le consommateur après avoir lancé le projet avec le script standard.

   ```bash
   kill -TERM "$(cat logs/credit/notification-service.pid)"
   ```

2. Prendre la décision conseiller pendant l’arrêt. Le service de crédit doit enregistrer la décision et publier l’événement.
3. Relancer le consommateur dans un terminal séparé avec la même base et le même groupe.

   ```bash
   java -jar notification-service/target/notification-service-0.0.1-SNAPSHOT.jar
   ```

4. Dans l’espace client, cliquer sur **Actualiser les notifications**. Vérifier la présence de la notification et du motif.
5. Depuis la racine, rejouer l’événement de décision correspondant à la référence Telegram. Le script reprend son identifiant et sa clé d’origine.

   ```bash
   ./scripts/replay-credit-decision.sh REFERENCE_TELEGRAM
   ```

6. Actualiser à nouveau les notifications. Une seule notification de décision doit être visible pour cette référence. Le service journalise `Événement de décision déjà traité` si le message a été consommé de nouveau.

![Demandes des deux canaux et notification unique après reprise et rejeu](screenshots/22-credit-client-notification.png)

### Suivre depuis Telegram

Envoyer `/suivi` pour afficher les cinq dernières demandes, ou `/suivi REFERENCE_TELEGRAM` pour consulter une demande précise. Le bot donne le statut et, si elle est traitée, le motif de décision. Le serveur MCP applique le même périmètre client que l’API Angular.

![Suivi de la demande acceptée depuis le simulateur Telegram](screenshots/23-credit-telegram-suivi.png)
