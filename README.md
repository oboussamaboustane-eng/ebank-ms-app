# E-Bank Microservices Application

Application bancaire distribuée qui gère des clients et leurs comptes. Elle comprend une architecture microservices Spring Cloud, un agent conversationnel connecté aux services par le protocole MCP et une interface web Angular.

**Auteur :** Oussama Boustane, 2ᵉ année du cycle ingénieur informatique, Université Mundiapolis

**Module :** Architecture JEE et Java avancé

## Sommaire

1. [Architecture](#architecture)
2. [Technologies](#technologies)
3. [Installation et démarrage](#installation-et-démarrage)
4. [Points d'accès](#points-daccès)
5. [Partie 1 : microservices](#partie-1--microservices)
6. [Partie 2 : agent IA et MCP](#partie-2--agent-ia-et-mcp)
7. [Partie 3 : interface Angular](#partie-3--interface-angular)

## Architecture

```mermaid
flowchart TB
    WEB["angular-front<br/>4200"] --> GW["gateway-service<br/>9999"]
    TG["Telegram"] <--> BOT
    DC["Discord"] <--> BOT
    GW --> CUST["customer-service<br/>8056"]
    GW --> BANK["ebank-service<br/>8057"]
    GW --> BOT["ebank-bot<br/>8058"]
    BOT -- MCP --> CUST
    BOT -- MCP --> BANK
    BOT --> LLM["LLM<br/>OpenAI ou Gemini"]
    BANK -- OpenFeign --> CUST
    CUST -. configuration .-> CONF["config-service<br/>8888"]
    BANK -. configuration .-> CONF
```

Tous les services Spring s'enregistrent auprès de `discovery-service` (port 8761).

| Module | Port | Rôle | Données |
| :--- | :---: | :--- | :--- |
| `discovery-service` | 8761 | Annuaire des services (Netflix Eureka) | En mémoire |
| `config-service` | 8888 | Configuration centralisée (Spring Cloud Config) | Dossier [`ebank-config-repo`](ebank-config-repo) de ce dépôt |
| `gateway-service` | 9999 | Point d'entrée unique (Spring Cloud Gateway) | Routage dynamique via Eureka |
| `customer-service` | 8056 | Gestion des clients, serveur MCP | H2 (`customers-db`) |
| `ebank-service` | 8057 | Gestion des comptes bancaires, serveur MCP | H2 (`account-db`) |
| `ebank-bot` | 8058 | Agent IA, client MCP, bots Telegram et Discord | Mémoire de conversation, en mémoire |
| `angular-front` | 4200 | Interface web | Via la Gateway |

## Technologies

| Domaine | Technologies |
| :--- | :--- |
| Backend | Java 21, Spring Boot 3.5.10, Spring Data JPA, H2 |
| Microservices | Spring Cloud 2025.0.0 : Eureka, Gateway, Config, OpenFeign, Resilience4j |
| Intelligence artificielle | Spring AI 1.1.2, Model Context Protocol (MCP) |
| Messagerie | API Telegram, API Discord |
| Frontend | Angular 21, Bootstrap 5, ngx-markdown |
| Documentation des API | springdoc-openapi (Swagger UI) |

## Installation et démarrage

### Prérequis

* JDK 21 ou plus récent
* Node.js et npm
* Une clé d'API OpenAI ou Google Gemini, pour le chatbot
* Une connexion Internet : `config-service` lit la configuration sur GitHub

### Récupérer le projet

```bash
git clone https://github.com/oboussamaboustane-eng/ebank-ms-app.git
cd ebank-ms-app
```

### Configurer le chatbot

Les clés sont lues dans des variables d'environnement et ne sont jamais enregistrées dans le dépôt.

| Variable | Obligatoire | Description |
| :--- | :---: | :--- |
| `AI_PROVIDER` | Non | `openai` (par défaut) ou `google-genai` |
| `OPENAI_API_KEY` | Avec `openai` | Clé OpenAI, modèle `gpt-4o` |
| `GEMINI_API_KEY` | Avec `google-genai` | Clé Google AI Studio, modèle `gemini-3.5-flash-lite` |
| `TELEGRAM_BOT_TOKEN` | Non | Active le bot Telegram |
| `TELEGRAM_BOT_USERNAME` | Non | Nom d'utilisateur du bot Telegram |
| `DISCORD_BOT_TOKEN` | Non | Active le bot Discord |

### Démarrer les services

Lancer chaque service dans un terminal séparé, en respectant cet ordre :

```bash
./mvnw -f discovery-service/pom.xml spring-boot:run
./mvnw -f config-service/pom.xml spring-boot:run
./mvnw -f customer-service/pom.xml spring-boot:run
./mvnw -f ebank-service/pom.xml spring-boot:run
./mvnw -f gateway-service/pom.xml spring-boot:run
./mvnw -f ebank-bot/pom.xml spring-boot:run
```

Sous Windows, remplacer `./mvnw` par `.\mvnw.cmd`. Depuis un IDE, il suffit d'exécuter la classe `*Application` de chaque module.

L'ordre est important pour deux raisons :

* `customer-service` et `ebank-service` lisent leur configuration sur `config-service` au démarrage ;
* `ebank-bot` se connecte au démarrage aux serveurs MCP de `customer-service` et `ebank-service`.

Démarrer ensuite l'interface web :

```bash
cd angular-front
npm install
npm start
```

## Points d'accès

| Ressource | Adresse |
| :--- | :--- |
| Interface web | `http://localhost:4200` |
| Tableau de bord Eureka | `http://localhost:8761` |
| Configuration de `ebank-service` | `http://localhost:8888/ebank-service/default` |
| Clients | `http://localhost:9999/CUSTOMER-SERVICE/customers` |
| Comptes bancaires | `http://localhost:9999/EBANK-SERVICE/accounts` |
| Paramètres reçus de `config-service` | `http://localhost:9999/EBANK-SERVICE/params` |
| Chatbot, réponse complète | `http://localhost:9999/EBANK-BOT/chat?query=Liste des clients` |
| Chatbot, réponse en streaming | `http://localhost:9999/EBANK-BOT/chatStream?query=Liste des clients` |
| Serveurs MCP | `http://localhost:8056/mcp` et `http://localhost:8057/mcp` |
| Swagger UI | `http://localhost:8056/swagger-ui.html` (également sur les ports 8057 et 8058) |

## Partie 1 : microservices

### 1.1 Service des clients

`customer-service` expose la liste des clients, la recherche par identifiant et la création. Test de `GET /customers` depuis Swagger UI : le service retourne les trois clients initialisés en base.

![Swagger UI de customer-service](screenshots/01-customer-swagger.png)

### 1.2 Service des comptes bancaires

`ebank-service` gère des comptes courants (`CURRENT_ACCOUNT`) et des comptes épargne (`SAVING_ACCOUNT`), chacun lié à un client par son identifiant. Test de `GET /accounts` depuis Swagger UI.

![Swagger UI de ebank-service](screenshots/02-ebank-swagger-initial.png)

### 1.3 Gateway

La Gateway est le point d'entrée unique de l'application. Cette première version utilisait des routes statiques : la requête `http://localhost:9999/customers` était transmise à `customer-service`.

![Routage par la Gateway](screenshots/03-gateway-static-routes.png)

### 1.4 Annuaire des services

Les services s'enregistrent auprès d'Eureka. La Gateway y trouve leur adresse et construit ses routes dynamiquement, à partir du nom du service.

![Tableau de bord Eureka](screenshots/04-eureka-dashboard.png)

### 1.5 Communication entre services

`ebank-service` interroge `customer-service` avec OpenFeign et ajoute à chaque compte les informations de son client.

![Comptes enrichis avec OpenFeign](screenshots/05-ebank-feign-enriched.png)

### 1.6 Tolérance aux pannes

Lorsque `customer-service` est arrêté, le circuit breaker Resilience4j appelle une méthode de repli. Les comptes restent accessibles et le client est affiché avec la valeur `Not Available`.

![Méthode de repli Resilience4j](screenshots/06-resilience4j-fallback.png)

### 1.7 Configuration centralisée

`config-service` distribue les propriétés stockées dans un dépôt Git : les paramètres communs (`application.properties`) et ceux propres à chaque service (`ebank-service.properties`). Lors de cette capture, le dépôt Git était local ; la configuration se trouve maintenant dans le dossier `ebank-config-repo`.

![Réponse de config-service](screenshots/07-config-server.png)

`customer-service` et `ebank-service` lisent ces propriétés au démarrage. L'adresse `/params` affiche les valeurs reçues par `ebank-service`.

![Paramètres reçus par ebank-service](screenshots/18-config-params.png)

## Partie 2 : agent IA et MCP

L'agent `EBankAiAgent` répond aux questions sur les clients et les comptes en langage naturel. Il ne contient aucun accès direct aux données : il utilise les outils que les microservices exposent par le protocole MCP (transport Streamable HTTP).

| Serveur MCP | Outils |
| :--- | :--- |
| `customer-service` | `getAllCustomers`, `findCustomerById`, `createCustomer` |
| `ebank-service` | `getAllBankAccounts`, `getBankAccountsByCustomerId`, `getBankAccountById`, `createBankAccount` |

Principaux choix de conception :

* **Outils :** l'agent découvre les outils au démarrage et les fournit au modèle de langage.
* **Prompt système :** il limite les réponses au domaine bancaire et interdit d'inventer des données.
* **Mémoire :** chaque conversation (web, Telegram, Discord) possède son propre `conversationId`.
* **Fournisseur :** le modèle de langage se choisit par configuration, sans modifier le code.

### 2.1 Test des outils avec un client MCP

MCP Inspector, connecté à `http://localhost:8056/mcp`, découvre les trois outils de `customer-service`. L'appel de `getAllCustomers` retourne les clients de la base.

![MCP Inspector](screenshots/12-mcp-inspector.png)

### 2.2 Intégration du chatbot

`ebank-bot` est enregistré dans Eureka avec les autres services, ce qui le rend accessible par la Gateway.

![ebank-bot dans Eureka](screenshots/08-eureka-ebank-bot.png)

Il expose deux points d'accès : `GET /chat` pour une réponse complète et `GET /chatStream` pour une réponse en streaming.

![Swagger UI de ebank-bot](screenshots/09-bot-swagger.png)

### 2.3 Test avec un client REST

Appel de `GET /chat` depuis Swagger UI : l'agent retourne la liste des clients, obtenue par MCP.

![Test du chatbot avec un client REST](screenshots/15-bot-rest-client.png)

### 2.4 Test avec Telegram

Conversation avec le bot `@ebank_oussama_bot`. Les réponses Markdown du modèle sont converties au format accepté par Telegram.

![Test du chatbot avec Telegram](screenshots/16-telegram-bot.png)

### 2.5 Test avec Discord

Sur un serveur Discord, le bot répond lorsqu'il est mentionné. Il répond également aux messages privés.

![Test du chatbot avec Discord](screenshots/17-discord-bot.png)

## Partie 3 : interface Angular

L'interface comporte trois pages : les comptes, les clients et le chatbot. Toutes les requêtes passent par la Gateway, qui n'autorise en CORS que `http://localhost:4200`. Un intercepteur HTTP affiche un indicateur de chargement pendant les requêtes.

### 3.1 Comptes bancaires

Liste des comptes avec leur solde, leur date de création, leur type et le nom du client.

![Page des comptes](screenshots/10-angular-accounts.png)

### 3.2 Clients

Liste des clients et formulaire d'ajout.

![Page des clients](screenshots/11-angular-customers.png)

### 3.3 Chatbot

La réponse s'affiche progressivement, au format Markdown. Pour cette question, l'agent utilise les outils des deux microservices.

![Page du chatbot](screenshots/13-angular-chatbot.png)

L'agent se souvient des informations données pendant la conversation et refuse de répondre aux questions hors sujet.

![Mémoire et limites de l'agent](screenshots/14-chatbot-memory.png)
