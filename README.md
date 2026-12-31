# 🏦 E-Bank Microservices Application (`ebank-ms-app`)

Architecture distribuée basée sur **Spring Boot 3.5.10**, **Spring Cloud 2025.0.0**, **Spring AI 1.1.2**, **Angular 21** et **Java 21/25**, développée dans le cadre du cycle d'ingénierie informatique à l'**Université Mundiapolis**.

---

## 🏗️ Architecture & Services

| Microservice | Port | Rôle | Stockage / Source |
| :--- | :---: | :--- | :--- |
| **`discovery-service`** | `8761` | Registre de découverte de services (**Netflix Eureka Server**) | En mémoire |
| **`config-service`** | `8888` | Serveur de configuration centralisée (**Spring Cloud Config Server**) | Dépôt GitHub, dossier [`ebank-config-repo`](ebank-config-repo) |
| **`gateway-service`** | `9999` | Point d'entrée unique et routage (**Spring Cloud Gateway**) | Routage via Eureka |
| **`customer-service`** | `8056` | Gestion des clients (REST, Swagger UI / OpenAPI) | H2 (`customer-db`) |
| **`ebank-service`** | `8057` | Gestion des comptes bancaires, **OpenFeign** & **Resilience4j** | H2 (`account-db`) |
| **`ebank-bot`** | `8058` | Agent IA (**Spring AI**), client **MCP**, clients **Telegram** et **Discord** | Mémoire de conversation (en mémoire) |
| **`angular-front`** | `4200` | Interface web : comptes, clients et chatbot en streaming | Via la Gateway |

---

## 🚀 Ordre de démarrage

1. **`DiscoveryServiceApplication`** (`8761`)
2. **`ConfigServiceApplication`** (`8888`) — avant `customer-service` et `ebank-service`, qui y lisent leur configuration au démarrage
3. **`CustomerServiceApplication`** (`8056`)
4. **`EbankServiceApplication`** (`8057`)
5. **`GatewayServiceApplication`** (`9999`)
6. **`EbankBotApplication`** (`8058`) — après `customer-service` et `ebank-service`, car il s'y connecte au démarrage via MCP
7. **`angular-front`** (`4200`) : `cd angular-front`, `npm install`, puis `npm start`

### Variables d'environnement de `ebank-bot`

Les clés ne sont **jamais** écrites dans le code ni commitées (dans IntelliJ : *Run > Edit Configurations > Environment variables*).

| Variable | Obligatoire | Rôle |
| :--- | :---: | :--- |
| `AI_PROVIDER` | Non | Fournisseur du LLM : `openai` (par défaut) ou `google-genai` (Gemini) |
| `OPENAI_API_KEY` | Avec `openai` | Clé de l'API OpenAI (modèle `gpt-4o`) |
| `GEMINI_API_KEY` | Avec `google-genai` | Clé Google AI Studio, offre gratuite (modèle `gemini-3.5-flash-lite`) |
| `TELEGRAM_BOT_TOKEN`, `TELEGRAM_BOT_USERNAME` | Non | Active le bot Telegram (créé avec @BotFather) |
| `DISCORD_BOT_TOKEN` | Non | Active le bot Discord (Discord Developer Portal) |

---

## 🔗 Endpoints principaux

* **Tableau de bord Eureka :** `http://localhost:8761`
* **Configuration centralisée (`ebank-service`) :** `http://localhost:8888/ebank-service/default`
* **Paramètres reçus de `config-service` :** `http://localhost:9999/EBANK-SERVICE/params` et `http://localhost:9999/CUSTOMER-SERVICE/params`
* **Clients via Gateway :** `http://localhost:9999/customers` (ou `/CUSTOMER-SERVICE/customers`)
* **Comptes enrichis via Gateway :** `http://localhost:9999/EBANK-SERVICE/accounts`
* **Chatbot via Gateway :** `http://localhost:9999/EBANK-BOT/chat?query=Liste des clients` (ou `/chatStream` en streaming)
* **Serveurs MCP :** `http://localhost:8056/mcp` et `http://localhost:8057/mcp`
* **Front Angular :** `http://localhost:4200`
* **Swagger UI (`ebank-bot`) :** `http://localhost:8058/swagger-ui.html`
* **Swagger UI (`customer-service`) :** `http://localhost:8056/swagger-ui.html`
* **Swagger UI (`ebank-service`) :** `http://localhost:8057/swagger-ui.html`

---

## 🤖 Partie 2 — Agent IA et MCP

| Microservice | Outils exposés via MCP (Streamable HTTP) |
| :--- | :--- |
| `customer-service` | `getAllCustomers`, `findCustomerById`, `createCustomer` |
| `ebank-service` | `getAllBankAccounts`, `getBankAccountsByCustomerId`, `getBankAccountById`, `createBankAccount` |

* L'agent `EBankAiAgent` découvre ces outils au démarrage et les fournit au LLM.
* Un prompt système limite ses réponses aux clients et aux comptes bancaires.
* Chaque conversation (web, Telegram, Discord) a sa propre mémoire grâce à un `conversationId`.
* `eureka.client.jersey.enabled=false` évite le conflit Jersey entre Eureka et la librairie Telegram.

## 🖥️ Partie 3 — Front-end Angular

* Pages **Comptes**, **Clients** (avec formulaire d'ajout) et **Chatbot** (réponse en streaming, affichée en Markdown).
* Un intercepteur HTTP affiche un indicateur de chargement pendant les requêtes.
* Toutes les requêtes passent par la Gateway, qui n'autorise en CORS que `http://localhost:4200`.

---

## 📸 Captures d'écran & Description détaillée

### 1. `01-customer-swagger.png` — Documentation & Test Swagger UI (`customer-service`)
* **Contexte & URL :** Interface Swagger UI / OpenAPI (`v0` / OAS 3.1, `/v3/api-docs`) ciblant `http://localhost:8056` sur l'endpoint **`GET /customers`** (`customer-rest-controller`).
* **Résultat observé :** Réponse **HTTP 200** retournant la liste JSON des clients initialisés en base (`id: 1` → `Oussama`, `oussama@mundiapolis.ma` ; `id: 2` → `Imane`, `imane@mundiapolis.ma` ; `id: 3` → `Yassine`, `yassine@mundiapolis.ma`), avec les opérations `POST /customers` et `GET /customers/{id}` également exposées.

![Customer Swagger UI](screenshots/01-customer-swagger.png)

### 2. `02-ebank-swagger-initial.png` — Documentation & Test Swagger UI (`ebank-service`)
* **Contexte & URL :** Interface Swagger UI / OpenAPI sur `http://localhost:8057` exécutant **`GET /accounts`** (`e-bank-rest-controller`).
* **Résultat observé :** Réponse **HTTP 200** listant les comptes bancaires (`id` sous forme d'UUID, `createdAt`, `balance`, `type` avec `CURRENT_ACCOUNT` et `SAVING_ACCOUNT`, `customerId`), ainsi que les schémas `BankAccount` et `Customer`.

![Ebank Swagger UI](screenshots/02-ebank-swagger-initial.png)

### 3. `03-gateway-static-routes.png` — Routage via Spring Cloud Gateway (`9999`)
* **Contexte & URL :** Requête HTTP envoyée directement au point d'entrée de la Gateway sur **`http://localhost:9999/customers`**.
* **Résultat observé :** La Gateway achemine correctement la requête vers `customer-service` et renvoie le tableau JSON des 3 clients (`Oussama`, `Imane`, `Yassine`).

![Gateway Routing](screenshots/03-gateway-static-routes.png)

### 4. `04-eureka-dashboard.png` — Enregistrement des microservices sur Eureka (`8761`)
* **Contexte & URL :** Tableau de bord **Spring Eureka** accessible sur **`http://localhost:8761`**.
* **Résultat observé :** Les instances **`CUSTOMER-SERVICE`** (`:8056`), **`EBANK-SERVICE`** (`:8057`) et **`GATEWAY-SERVICE`** (`:9999`) sont toutes enregistrées et déclarées en statut **`UP (1)`**.

![Eureka Dashboard](screenshots/04-eureka-dashboard.png)

### 5. `05-ebank-feign-enriched.png` — Enrichissement des comptes via OpenFeign
* **Contexte & URL :** Appel **`http://localhost:9999/EBANK-SERVICE/accounts`** passant par la Gateway vers `ebank-service`, qui interroge `customer-service` via le client déclaratif **OpenFeign**.
* **Résultat observé :** Chaque compte (`CURRENT_ACCOUNT` et `SAVING_ACCOUNT` avec son solde et son `customerId` `1`, `2` ou `3`) intègre désormais l'objet **`customer`** complet correspondant (`Oussama`, `Imane` ou `Yassine` avec son adresse `@mundiapolis.ma`).

![OpenFeign Enriched](screenshots/05-ebank-feign-enriched.png)

### 6. `06-resilience4j-fallback.png` — Circuit Breaker & Fallback avec Resilience4j
* **Contexte & URL :** Même endpoint **`http://localhost:9999/EBANK-SERVICE/accounts`** interrogé alors que **`customer-service` (`8056`)** est arrêté.
* **Résultat observé :** Au lieu d'une erreur `500` ou d'un échec global, le mécanisme **Resilience4j** active la méthode de repli (fallback) : la liste des comptes est toujours retournée et chaque champ `customer` affiche `"name":"Not Available"` et `"email":"Not Available"`.

![Resilience4j Fallback](screenshots/06-resilience4j-fallback.png)

### 7. `07-config-server.png` — Configuration centralisée avec Spring Cloud Config Server (`8888`)
* **Contexte & URL :** Requête de configuration sur **`http://localhost:8888/ebank-service/default`** servie par `config-service`. Sur cette capture, la configuration venait d'un dépôt Git local ; elle est maintenant dans le dossier `ebank-config-repo` de ce dépôt GitHub.
* **Résultat observé :** Le serveur de configuration retourne les sources de propriétés fusionnées pour le profil `default` : `ebank-service.properties` (`ebank.params.a=555`, `ebank.params.b=666`) et `application.properties` (`global.params.p1=111`, `global.params.p2=222`).

![Config Server](screenshots/07-config-server.png)

### 8. `08-eureka-ebank-bot.png` — Enregistrement de `ebank-bot` sur Eureka
* **Contexte & URL :** Tableau de bord Eureka sur **`http://localhost:8761`**.
* **Résultat observé :** `EBANK-BOT` (`:8058`) est enregistré en statut **`UP`** avec les trois autres services.

![Eureka avec ebank-bot](screenshots/08-eureka-ebank-bot.png)

### 9. `09-bot-swagger.png` — Endpoints du chatbot
* **Contexte & URL :** Swagger UI de `ebank-bot` sur **`http://localhost:8058/swagger-ui.html`**.
* **Résultat observé :** Les endpoints **`GET /chat`** (réponse complète) et **`GET /chatStream`** (streaming).

![Swagger ebank-bot](screenshots/09-bot-swagger.png)

### 10. `10-angular-accounts.png` — Page Comptes du front Angular
* **Contexte & URL :** **`http://localhost:4200/accounts`**, données chargées via la Gateway.
* **Résultat observé :** Les 15 comptes avec solde, date de création, type et nom du client.

![Page Comptes](screenshots/10-angular-accounts.png)

### 11. `11-angular-customers.png` — Page Clients du front Angular
* **Contexte & URL :** **`http://localhost:4200/customers`**.
* **Résultat observé :** La liste des clients et le formulaire d'ajout.

![Page Clients](screenshots/11-angular-customers.png)

### 12. `12-mcp-inspector.png` — Test des outils avec un client MCP
* **Contexte & URL :** **MCP Inspector** connecté à **`http://localhost:8056/mcp`** (Streamable HTTP).
* **Résultat observé :** Les 3 outils de `customer-service` sont découverts ; `getAllCustomers` retourne les clients de la base.

![MCP Inspector](screenshots/12-mcp-inspector.png)

### 13. `13-angular-chatbot.png` — Page Chatbot du front Angular
* **Contexte & URL :** **`http://localhost:4200/bot`**, LLM Gemini, réponse reçue en streaming via la Gateway.
* **Résultat observé :** L'agent appelle les outils MCP des deux microservices et affiche les clients et les comptes en Markdown.

![Page Chatbot](screenshots/13-angular-chatbot.png)

### 14. `14-chatbot-memory.png` — Mémoire et limites de l'agent
* **Contexte & URL :** **`http://localhost:4200/bot`**, trois questions dans la même conversation.
* **Résultat observé :** L'agent se souvient du nom de l'utilisateur et répond « Je ne sais pas » à une question hors sujet.

![Mémoire du chatbot](screenshots/14-chatbot-memory.png)

### 15. `15-bot-rest-client.png` — Test du chatbot avec un client REST
* **Contexte & URL :** Requête **`GET /chat`** exécutée depuis Swagger UI sur **`http://localhost:8058/swagger-ui.html`**.
* **Résultat observé :** Code 200 ; l'agent retourne la liste des clients, récupérée via MCP.

![Test REST du chatbot](screenshots/15-bot-rest-client.png)

### 16. `16-telegram-bot.png` — Test du chatbot avec un client Telegram
* **Contexte & URL :** Conversation avec le bot **`@ebank_oussama_bot`** sur Telegram Web.
* **Résultat observé :** L'agent répond à `/start`, puis retourne la liste des clients récupérée via MCP.

![Bot Telegram](screenshots/16-telegram-bot.png)

### 17. `17-discord-bot.png` — Test du chatbot avec un client Discord
* **Contexte & URL :** Salon `#général` d'un serveur de test, où le bot **`@ebank-bot`** est mentionné.
* **Résultat observé :** Le bot retourne la liste des clients récupérée via MCP.

![Bot Discord](screenshots/17-discord-bot.png)

### 18. `18-config-params.png` — Paramètres lus depuis `config-service`
* **Contexte & URL :** **`http://localhost:9999/EBANK-SERVICE/params`**, via la Gateway.
* **Résultat observé :** `ebank-service` affiche les paramètres globaux (`p1`, `p2`) et ses propres paramètres (`a`, `b`), reçus de `config-service` au démarrage.

![Paramètres de configuration](screenshots/18-config-params.png)

---

## 👤 Auteur

* **Oussama Boustane** — 2ᵉ année Cycle Ingénieur Informatique, Université Mundiapolis
* GitHub : [@oboussamaboustane-eng](https://github.com/oboussamaboustane-eng)
