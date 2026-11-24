# 🏦 E-Bank Microservices Application (`ebank-ms-app`)

Architecture distribuée basée sur **Spring Boot 3.5.10**, **Spring Cloud 2025.0.0** et **Java 21/25**, développée dans le cadre du cycle d'ingénierie informatique à l'**Université Mundiapolis**.

---

## 🏗️ Architecture & Services

| Microservice | Port | Rôle | Stockage / Source |
| :--- | :---: | :--- | :--- |
| **`discovery-service`** | `8761` | Registre de découverte de services (**Netflix Eureka Server**) | En mémoire |
| **`config-service`** | `8888` | Serveur de configuration centralisée (**Spring Cloud Config Server**) | Dépôt Git local (`~/ebank-config-repo`) |
| **`gateway-service`** | `9999` | Point d'entrée unique et routage (**Spring Cloud Gateway**) | Routage via Eureka |
| **`customer-service`** | `8056` | Gestion des clients (REST, Swagger UI / OpenAPI) | H2 (`customer-db`) |
| **`ebank-service`** | `8057` | Gestion des comptes bancaires, **OpenFeign** & **Resilience4j** | H2 (`account-db`) |

---

## 🚀 Ordre de démarrage

1. **`DiscoveryServiceApplication`** (`8761`)
2. **`ConfigServiceApplication`** (`8888`)
3. **`CustomerServiceApplication`** (`8056`)
4. **`EbankServiceApplication`** (`8057`)
5. **`GatewayServiceApplication`** (`9999`)

---

## 🔗 Endpoints principaux

* **Tableau de bord Eureka :** `http://localhost:8761`
* **Configuration centralisée (`ebank-service`) :** `http://localhost:8888/ebank-service/default`
* **Clients via Gateway :** `http://localhost:9999/customers` (ou `/CUSTOMER-SERVICE/customers`)
* **Comptes enrichis via Gateway :** `http://localhost:9999/EBANK-SERVICE/accounts`
* **Swagger UI (`customer-service`) :** `http://localhost:8056/swagger-ui.html`
* **Swagger UI (`ebank-service`) :** `http://localhost:8057/swagger-ui.html`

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
* **Contexte & URL :** Requête de configuration sur **`http://localhost:8888/ebank-service/default`** servie par `config-service` depuis le dépôt Git local `file:///Users/oussamaboustane/ebank-config-repo`.
* **Résultat observé :** Le serveur de configuration retourne les sources de propriétés fusionnées pour le profil `default` : `ebank-service.properties` (`ebank.params.a=555`, `ebank.params.b=666`) et `application.properties` (`global.params.p1=111`, `global.params.p2=222`).

![Config Server](screenshots/07-config-server.png)

---

## 👤 Auteur

* **Oussama Boustane** — 2ᵉ année Cycle Ingénieur Informatique, Université Mundiapolis
* GitHub : [@oboussamaboustane-eng](https://github.com/oboussamaboustane-eng)
  EOF