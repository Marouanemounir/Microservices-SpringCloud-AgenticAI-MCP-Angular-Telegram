# Microservices-SpringCloud-AgenticAI-MCP-Angular-Telegram

E-Bank : demande de crédit déposée depuis Angular ou Telegram, traitée par un conseiller.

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

## Captures d'écran
À ajouter dans `docs/captures/`.
