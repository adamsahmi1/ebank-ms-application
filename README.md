# eBank : application bancaire en microservices avec chatbot IA

Application de gestion de clients et de comptes bancaires en architecture microservices, avec un chatbot relié aux services métier par MCP et une interface Angular.

Projet réalisé en suivant le cours du Professeur Mohamed Youssfi.

## Architecture

```mermaid
flowchart LR
    Web[Angular :4200] --> GW[gateway-service :9999]
    TG[Telegram] --> BOT
    DC[Discord] --> BOT
    GW --> CS[customer-service :8056]
    GW --> ES[ebank-service :8057]
    GW --> BOT[ebank-bot :8058]
    ES -- OpenFeign --> CS
    BOT -- MCP --> CS
    BOT -- MCP --> ES
    BOT --> LLM[OpenAI gpt-4o]
```

Les services s'enregistrent dans `discovery-service` (Eureka), et la gateway les retrouve par leur nom.

| Module | Port | Rôle |
|---|---|---|
| `discovery-service` | 8761 | Annuaire Eureka |
| `gateway-service` | 9999 | Point d'entrée unique, routage dynamique et CORS |
| `customer-service` | 8056 | Gestion des clients, serveur MCP |
| `ebank-service` | 8057 | Gestion des comptes, serveur MCP |
| `ebank-bot` | 8058 | Chatbot Spring AI, client MCP, bots Telegram et Discord |
| `angular-front` | 4200 | Interface web |

## Technologies

- **Backend :** Java 25, Spring Boot 4.2, Spring Cloud (Gateway, Eureka, OpenFeign), Resilience4j, Spring Data JPA, H2
- **IA :** Spring AI 2.1, MCP, OpenAI
- **Frontend :** Angular 21, Bootstrap 5, ngx-markdown

## Fonctionnalités

- Consultation et ajout de clients et de comptes par API REST
- Tolérance aux pannes : si `customer-service` ne répond pas, `ebank-service` utilise un client par défaut
- Chatbot qui interroge les clients et les comptes avec les outils MCP
- Mémoire de la conversation et prompt système limité aux sujets de la banque
- Réponses du chatbot en streaming et en Markdown dans Angular
- Accès au chatbot depuis le web, Telegram et Discord
- Spinner global géré par un intercepteur HTTP

## Lancer le projet

### Prérequis

- JDK 25
- Node.js 22 et npm
- Une clé OpenAI avec des crédits, un token de bot Discord et un token de bot Telegram

### 1. Variables d'environnement

`ebank-bot` a besoin de ces trois variables. Elles ne doivent jamais être écrites dans le code ni commitées.

| Variable | Contenu |
|---|---|
| `OPENAI_API_KEY` | Clé API OpenAI |
| `DISCORD_TOKEN` | Token du bot Discord |
| `TELEGRAM_TOKEN` | Token du bot Telegram |

Dans IntelliJ : **Run > Edit Configurations > Environment variables**.

### 2. Backend

Démarrer les services dans cet ordre, depuis IntelliJ ou avec `./mvnw spring-boot:run` dans le dossier de chaque module :

1. `discovery-service`
2. `customer-service`
3. `ebank-service`
4. `gateway-service`
5. `ebank-bot`, une fois `customer-service` et `ebank-service` démarrés, car il s'y connecte au lancement

La gateway peut mettre environ 30 secondes à trouver un service qui vient de démarrer.

### 3. Frontend

```bash
cd angular-front
npm install
npm start
```

Si `npm install` échoue avec `Cannot read properties of null (reading 'edgesOut')`, utiliser `npx npm@11 install`.

L'application est disponible sur http://localhost:4200.

## Adresses utiles

| Adresse | Contenu |
|---|---|
| http://localhost:4200/accounts | Liste des comptes |
| http://localhost:4200/bot | Chatbot |
| http://localhost:8761 | Tableau de bord Eureka |
| http://localhost:9999/CUSTOMER-SERVICE/customers | Clients, par la gateway |
| http://localhost:9999/EBANK-SERVICE/accounts | Comptes, par la gateway |
| http://localhost:9999/EBANK-BOT/chat?query=Liste%20les%20clients | Réponse complète du chatbot |
| http://localhost:9999/EBANK-BOT/chatStream?query=Liste%20les%20clients | Réponse du chatbot en streaming |
| http://localhost:8057/swagger-ui/index.html | Documentation de l'API des comptes |

## Outils MCP

| Service | Outils |
|---|---|
| `customer-service` | Lister les clients, chercher un client par identifiant, ajouter un client |
| `ebank-service` | `getAllBankAccounts`, `getBankAccountById`, `save` |

## Captures d'écran

### Liste des comptes dans Angular

![Liste des comptes](docs/screenshots/angular-accounts.jpg)

### Page du chatbot

![Page du chatbot](docs/screenshots/angular-bot.jpg)

### Services enregistrés dans Eureka

![Tableau de bord Eureka](docs/screenshots/eureka.jpg)

### Clients par la gateway

![Clients par la gateway](docs/screenshots/gateway-customers.jpg)

### Documentation Swagger d'ebank-service

![Swagger](docs/screenshots/swagger-ebank-service.jpg)

## Limites connues

- Les bases H2 sont en mémoire : les données sont recréées à chaque démarrage.
- La mémoire du chatbot est commune à tous les utilisateurs et disparaît au redémarrage.
