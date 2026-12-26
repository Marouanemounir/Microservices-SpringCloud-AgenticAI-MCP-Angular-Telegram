# Plan d'implémentation E-Bank (suite : demandes de crédit)

## Choix techniques
- PostgreSQL (une base par nouveau service), Keycloak, Kafka : Docker Compose.
- L'identité du client vient du jeton (`customer_id`), jamais du corps de la requête.
- Liaison Telegram par code à usage unique ; confirmation vérifiée par le code Java.
- Kafka : topic `credit-events`, clé = référence, table outbox.
- Limites : 1 000 à 500 000 MAD, 6 à 84 mois. Extension : suivi des demandes via Telegram.

## Étapes (un commit et un push par étape)
0. Plan et hygiène Git
1. Modules Maven
2. PostgreSQL et Keycloak
3. Service de crédit
4. Sécurité des API
5. Gateway et CORS
6. Angular : connexion
7. Angular : espace client
8. Tableau de bord conseiller
9. Événements Kafka
10. Notifications
11. Liaison Telegram
12. Dépôt Telegram via MCP
13. Suivi Telegram (extension)
14. README et schéma
