# eBank

**Application bancaire en microservices, avec un chatbot IA et une interface Angular.**

![Java 25](https://img.shields.io/badge/Java-25-007396)
![Spring Boot 4.2](https://img.shields.io/badge/Spring%20Boot-4.2-6DB33F)
![Spring AI 2.1](https://img.shields.io/badge/Spring%20AI-2.1-6DB33F)
![Angular 21](https://img.shields.io/badge/Angular-21-DD0031)

eBank permet de gérer des clients et leurs comptes bancaires. On peut consulter les données dans l'interface web, ou poser une question en français au chatbot, qui va chercher la réponse dans les microservices.

Projet réalisé en suivant le cours du Professeur Mohamed Youssfi.

**Sommaire :** [Architecture](#architecture) · [Fonctionnalités](#fonctionnalités) · [Installation](#installation) · [API](#api) · [Limites](#limites)

## Architecture

```mermaid
flowchart LR
    Web[Angular] --> GW[Gateway]
    GW --> CS[customer-service]
    GW --> ES[ebank-service]
    GW --> BOT[ebank-bot]
    TG[Telegram] --> BOT
    DC[Discord] --> BOT
    ES -- OpenFeign --> CS
    BOT -- MCP --> CS
    BOT -- MCP --> ES
    BOT --> LLM[OpenAI]
```

| Module | Port | Rôle | Technologies |
|---|---|---|---|
| `discovery-service` | 8761 | Annuaire des services | Eureka |
| `gateway-service` | 9999 | Point d'entrée unique | Spring Cloud Gateway |
| `customer-service` | 8056 | Gestion des clients | Spring Data JPA, H2, serveur MCP |
| `ebank-service` | 8057 | Gestion des comptes | Spring Data JPA, H2, OpenFeign, Resilience4j, serveur MCP |
| `ebank-bot` | 8058 | Chatbot | Spring AI, client MCP, Telegram, Discord |
| `angular-front` | 4200 | Interface web | Angular, Bootstrap, ngx-markdown |

## Fonctionnalités

<table>
  <tr>
    <td width="55%"><img src="docs/screenshots/angular-accounts.jpg" alt="Liste des comptes dans Angular"></td>
    <td width="45%">
      <h3>Consultation des comptes</h3>
      <p>La page <code>/accounts</code> affiche tous les comptes avec leur solde, leur type et leur client.</p>
      <ul>
        <li>Les données passent par la gateway.</li>
        <li>Un spinner s'affiche pendant le chargement.</li>
        <li>Un message apparaît si la requête échoue.</li>
      </ul>
    </td>
  </tr>
  <tr>
    <td><img src="docs/screenshots/angular-bot.jpg" alt="Réponse du chatbot aux comptes du client 2"></td>
    <td>
      <h3>Chatbot bancaire</h3>
      <p>Sur la page <code>/bot</code>, on demande ici « Quels sont les comptes du client 2 ? » et le chatbot répond avec les vraies données de la banque.</p>
      <ul>
        <li>Le chatbot interroge les services avec les outils MCP.</li>
        <li>La réponse s'affiche au fur et à mesure, en Markdown.</li>
        <li>Il garde le fil de la conversation et refuse les questions hors sujet.</li>
        <li>Il répond aussi sur Telegram et Discord.</li>
      </ul>
    </td>
  </tr>
  <tr>
    <td><img src="docs/screenshots/eureka.jpg" alt="Services enregistrés dans Eureka"></td>
    <td>
      <h3>Découverte des services</h3>
      <p>Chaque microservice s'enregistre dans Eureka au démarrage. Les autres le retrouvent par son nom, sans connaître son adresse.</p>
    </td>
  </tr>
  <tr>
    <td><img src="docs/screenshots/gateway-customers.jpg" alt="Clients renvoyés par la gateway"></td>
    <td>
      <h3>Point d'entrée unique</h3>
      <p>La gateway crée ses routes à partir d'Eureka. Ici, <code>/CUSTOMER-SERVICE/customers</code> renvoie la liste des clients. Elle autorise aussi les appels du front (CORS).</p>
    </td>
  </tr>
  <tr>
    <td><img src="docs/screenshots/swagger-ebank-service.jpg" alt="Documentation Swagger d'ebank-service"></td>
    <td>
      <h3>API documentée et tolérante aux pannes</h3>
      <p>Swagger décrit l'API de chaque service métier. Si <code>customer-service</code> est en panne, <code>ebank-service</code> continue de répondre avec un client par défaut grâce à Resilience4j.</p>
    </td>
  </tr>
</table>

## Installation

### Prérequis

- JDK 25
- Node.js 22
- Une clé API OpenAI, un token de bot Discord et un token de bot Telegram

### 1. Configurer les clés

`ebank-bot` lit ses clés dans des variables d'environnement. Dans IntelliJ, elles se définissent dans **Run > Edit Configurations > Environment variables**.

| Variable | Contenu |
|---|---|
| `OPENAI_API_KEY` | Clé API OpenAI |
| `DISCORD_TOKEN` | Token du bot Discord |
| `TELEGRAM_TOKEN` | Token du bot Telegram |

> Ne jamais écrire ces valeurs dans le code ni les commiter.

#### Utiliser Groq à la place d'OpenAI (facultatif)

Le projet utilise OpenAI (`gpt-4o`) par défaut. Sans crédits OpenAI, on peut utiliser Groq, qui propose une API compatible et un plan gratuit. La capture du chatbot ci-dessus a été faite avec Groq.

1. Mettre une clé Groq dans `OPENAI_API_KEY`.
2. Créer le fichier `config/application.properties` à la racine du projet, sans le commiter :

```properties
spring.ai.openai.base-url=https://api.groq.com/openai/v1
spring.ai.openai.chat.model=openai/gpt-oss-120b
spring.ai.openai.chat.replay-reasoning-content=false
```

3. Lancer `ebank-bot` depuis la racine du projet, comme le fait IntelliJ.

Pour revenir à OpenAI, supprimer ce fichier et remettre une clé OpenAI.

### 2. Démarrer le backend

Lancer `./mvnw spring-boot:run` dans chaque dossier, ou démarrer les applications depuis IntelliJ, dans cet ordre :

1. `discovery-service`
2. `customer-service`
3. `ebank-service`
4. `gateway-service`
5. `ebank-bot`

`ebank-bot` se connecte aux deux services métier au lancement : ils doivent déjà tourner. La gateway peut mettre environ 30 secondes à détecter un nouveau service.

### 3. Démarrer le frontend

```bash
cd angular-front
npm install
npm start
```

L'application s'ouvre sur http://localhost:4200.

Si `npm install` échoue avec l'erreur `reading 'edgesOut'`, utiliser `npx npm@11 install`.

## API

Toutes les adresses passent par la gateway : `http://localhost:9999`.

| Méthode | Chemin | Description |
|---|---|---|
| `GET` | `/CUSTOMER-SERVICE/customers` | Liste des clients |
| `GET` | `/CUSTOMER-SERVICE/customers/{id}` | Un client |
| `POST` | `/CUSTOMER-SERVICE/customers` | Ajouter un client |
| `GET` | `/EBANK-SERVICE/accounts` | Liste des comptes |
| `GET` | `/EBANK-SERVICE/accounts/{id}` | Un compte |
| `POST` | `/EBANK-SERVICE/accounts` | Ajouter un compte |
| `GET` | `/EBANK-BOT/chat?query=...` | Réponse complète du chatbot |
| `GET` | `/EBANK-BOT/chatStream?query=...` | Réponse du chatbot en streaming |

Documentation Swagger : [clients](http://localhost:8056/swagger-ui/index.html) et [comptes](http://localhost:8057/swagger-ui/index.html).

## Limites

- Les bases H2 sont en mémoire : les données sont recréées à chaque démarrage.
- La mémoire du chatbot est commune à tous les utilisateurs et disparaît au redémarrage.
