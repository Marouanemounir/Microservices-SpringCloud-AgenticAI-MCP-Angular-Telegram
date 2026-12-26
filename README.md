# Microservices-SpringCloud-AgenticAI-MCP-Angular-Telegram

E-Bank : demande de crédit déposée depuis Angular ou Telegram, traitée par un conseiller.

Rapport : [docs/Rapport_EBank.pdf](docs/Rapport_EBank.pdf)

## Architecture
```mermaid
flowchart LR
  Client([Client]) --> Angular
  Conseiller([Conseiller]) --> Angular
  Client --> Telegram
  Angular -- OpenID Connect --> Keycloak
  Angular -- JWT --> Gateway
  Telegram -- long polling --> Bot[ebank-bot]
  Bot -- client credentials --> Keycloak
  Bot -- "MCP (rôle BOT)" --> Credit[credit-service]
  Gateway --> Credit
  Gateway --> Notif[notification-service]
  Gateway --> Customer[customer-service]
  Gateway --> Ebank[ebank-service]
  Credit --> DB1[(credit_db)]
  Credit -- "outbox → credit-events" --> Kafka
  Kafka --> Notif
  Notif --> DB2[(notification_db)]
  Bot -- MCP --> Customer
  Bot -- MCP --> Ebank
```
Tous les services s'enregistrent dans Eureka (`discovery-service`) et vérifient les jetons Keycloak.

## Prérequis
Java 21, Maven, Node 24, Docker. Facultatif : `OPENAI_API_KEY` (agent `/chat` du conseiller) et
`TELEGRAM_BOT_TOKEN` (créé avec @BotFather). Ne jamais les committer.

## Lancement
Les ports 8761, 9999 et 8280 doivent être libres.

Les variables d'environnement se définissent dans le terminal qui lance `ebank-bot`
(le fichier `.env` n'est pas lu automatiquement) :
```bash
export TELEGRAM_BOT_TOKEN=votre_jeton
export OPENAI_API_KEY=votre_cle
```

```bash
docker compose up -d
mvn package
```
Puis, dans cet ordre, un terminal par service (`java -jar <service>/target/<service>-0.0.1-SNAPSHOT.jar`) :

| Service | Port |
|---|---|
| discovery-service | 8761 |
| gateway-service | 9999 |
| customer-service | 8056 |
| ebank-service | 8057 |
| credit-service | 8059 |
| notification-service | 8060 |
| ebank-bot (en dernier, avec les variables d'environnement) | 8058 |

```bash
cd web && npm install && npm start
```
Application : http://localhost:4200. Après le démarrage, la gateway met environ 30 s à connaître les services.

## Comptes de démonstration (usage local uniquement)
| Utilisateur | Mot de passe | Rôle | Client |
|---|---|---|---|
| client1 | demo123 | CLIENT | 1 |
| client2 | demo123 | CLIENT | 2 |
| conseiller | demo123 | CONSEILLER | |

Keycloak : http://localhost:8280 (admin / admin). Le realm est importé depuis `infra/keycloak`.

## Kafka
Broker `localhost:9092`, topic `credit-events` (créé par `credit-service`), clé = référence.
Événements : `DEMANDE_CREEE`, `DECISION_PRISE`, chacun avec un `eventId` unique.
Consommateur : groupe `notification-service`.

## Telegram
Dans Angular (client) : « Associer mon compte Telegram », puis envoyer `/lier CODE` au bot.
Commandes : `/credit`, `/annuler`, `/statut` (extension choisie : suivi des demandes).

## Scénarios à tester
1. Avec client1, déposer une demande depuis Angular puis une autre depuis Telegram (`/credit`, répondre `OUI`).
2. Avec le conseiller, retrouver les deux, traiter celle de Telegram, vérifier le tableau de bord.
3. Avec client1, vérifier le statut et la notification.
4. Avec client2, `GET /demandes/{reference}` de client1 répond 403 ; un client reçoit 403 sur `/demandes/stats` et sur la décision.
5. Commencer `/credit` puis `/annuler` (ou répondre autre chose que `OUI`) : aucune demande créée.
6. Arrêter `notification-service`, prendre une décision, redémarrer : la notification arrive.
7. Rejouer les événements, puis vérifier qu'il n'y a pas de doublon :
```bash
docker compose exec postgres psql -U ebank -d credit_db -c "update evenement set publie=false"
```

## Tester les refus d'accès (403)
Obtenir un jeton pour chaque client :
```bash
token() { curl -s http://localhost:8280/realms/ebank/protocol/openid-connect/token -d grant_type=password -d client_id=ebank-web -d username=$1 -d password=demo123 | sed 's/.*"access_token":"\([^"]*\)".*/\1/'; }
```
Indiquer la référence d'une demande de client1 :
```bash
REF=CR-XXXXXXXX
```
Un autre client consulte la demande :
```bash
curl -i http://localhost:9999/demandes/$REF -H "Authorization: Bearer $(token client2)"
```
Un client accède au tableau de bord :
```bash
curl -i http://localhost:9999/demandes/stats -H "Authorization: Bearer $(token client1)"
```
Un client prend une décision :
```bash
curl -i -X PUT http://localhost:9999/demandes/$REF/decision -H "Authorization: Bearer $(token client1)" -H "Content-Type: application/json" -d '{"accepte":true,"motif":"test"}'
```
Les trois réponses attendues sont `403`.

## Résultats de la démonstration complète

Les deux demandes ont été déposées avec le compte de démonstration `client1`.

| Canal | Référence | Montant | Durée | Statut final |
|---|---|---:|---:|---|
| Angular | `CR-73DF1E77` | 25 000 MAD | 36 mois | `EN_ATTENTE` |
| Telegram | `CR-B6262368` | 20 000 MAD | 24 mois | `ACCEPTEE` |

Le conseiller a accepté `CR-B6262368` avec le motif « Dossier complet pour la démonstration ». Le tableau de bord est passé de 2 demandes en attente et 0 acceptée à 1 en attente et 1 acceptée.

![Tableau de bord conseiller après la décision sur CR-B6262368](docs/captures/demo-tableau-conseiller.jpg)

Le consommateur `notification-service` a été arrêté avant la décision. L’événement `DECISION_PRISE` a été publié sur `credit-events` pendant l’arrêt. Le compte client est passé de 0 notification pour cette référence à 1 après le redémarrage.

![Espace de client1 avec les deux demandes et une seule notification pour CR-B6262368](docs/captures/demo-client-notification.jpg)

| Contrôle d’accès | Réponse observée |
|---|---|
| `client2` consulte `GET /demandes/CR-B6262368` | `403` |
| `client1` consulte `GET /demandes/stats` | `403` |
| `client1` appelle `PUT /demandes/CR-B6262368/decision` | `403` |

Seul l’événement de décision `5816f13d-dd11-4e7c-8d5e-aff1f11c358d` a été rejoué, avec le même identifiant et la référence comme clé Kafka. L’offset consommé est passé de 3 à 4, avec un retard final de 0. Le nombre de notifications pour `CR-B6262368` est resté à 1, avec le même identifiant et le même horodatage.

## Captures d'écran
Images prises sur les données de démonstration.

### Connexion Keycloak
![Connexion Keycloak](docs/captures/1-connexion.png)

### Dépôt depuis Angular
![Dépôt depuis Angular](docs/captures/2-depot-angular.png)

### Dépôt depuis Telegram

Sur le bot Telegram, `client1` associe son compte, confirme un dépôt de 20 000 MAD sur 24 mois et retrouve la référence `CR-B6262368` avec `/statut`.

![Liaison du compte, confirmation du dépôt et suivi sur le bot Telegram](docs/captures/3-depot-telegram.png)

La même demande apparaît dans l’espace client Angular avec le canal `TELEGRAM` et le statut `EN_ATTENTE`.

![Demande CR-B6262368 visible dans l’espace client Angular](docs/captures/3b-demande-telegram-angular.png)

### Tableau de bord conseiller
![Tableau de bord conseiller](docs/captures/4-tableau-de-bord.png)

### Notification du client
![Notification du client](docs/captures/5-notification.png)

### Refus 403
![Refus 403](docs/captures/6-refus-403.png)
