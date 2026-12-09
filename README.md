# Lab 10 – Config Server (Git), Eureka, API Gateway and an AI Q&A service (Ollama)

Lab 10 builds on Lab 9's `customer_service` and `order_service` and adds:

- **Config in Git.** Every service's `.yml` config, MySQL passwords included, lives in the `config-repo/` folder of this repo (branch `lab10`). The Config Server clones the repo and hands each service its file when the service starts.
- **Eureka + API Gateway.** Services register with Eureka by name. Postman only talks to the gateway on port 8080, and the gateway finds each service through Eureka (`lb://service-name`). The gateway uses `spring-cloud-starter-gateway-server-webflux`.
- **Two new services:** `product_service` (product catalogue, MySQL) and `ai_service`, which answers questions about orders with a local Ollama model.
- **1 database + 1 dataset for the AI.** `ai_service` loads `customer_orders.csv` (28 orders, customers 101–110) into the MySQL database `ai_db` and answers from it, e.g. "How many orders does customer 101 order?" → 3, and "Who orders what?" → "… Customer 102 has ordered Samsung 29 …".

```
                        Postman
                           │  http://localhost:8080/api/...
                           ▼
 ┌──────────────┐   ┌──────────────┐    looks up services    ┌──────────────┐
 │ Config Server│◄──│ API Gateway  │────────────────────────►│ Eureka Server│
 │    :8888     │   │    :8080     │                         │    :8761     │
 └──────┬───────┘   └──────┬───────┘                         └──────▲───────┘
        │ clones           │ lb://customer-service, lb://order-service,  │ every service
        ▼                  │ lb://product-service,  lb://ai-service      │ registers here
  GitHub: this repo        ▼                                             │
  branch lab10      customer-service :8081 ──(RestClient, Eureka)──► order-service :9090
  config-repo/*.yml       MySQL customer_db                              MongoDB order_db
                    product-service  :8082     ai-service :8083 ──► Ollama :11434 (llama3.2)
                          MySQL product_db           MySQL ai_db ◄── customer_orders.csv
```

| App | Folder | Port | Spring name | Storage |
|---|---|---|---|---|
| Config Server | `config_server` | 8888 | `config-server` | Git (`config-repo/`) |
| Eureka Server | `eureka_server` | 8761 | `eureka-server` | – |
| API Gateway | `api_gateway` | 8080 | `api-gateway` | – |
| Customer service | `customer_service` | 8081 (was 8080 in Lab 9) | `customer-service` | MySQL `customer_db` |
| Order service | `order_service` | 9090 | `order-service` | MongoDB `order_db` |
| Product service (new) | `product_service` | 8082 | `product-service` | MySQL `product_db` |
| AI service (new) | `ai_service` | 8083 | `ai-service` | MySQL `ai_db` + dataset |

Customer service moved to 8081 because the gateway now owns 8080. The Spring names use `-` instead of Lab 9's `_` because Eureka and the gateway use the name as a host name, and `_` isn't allowed in a host name.

## Config in Git (`config-repo/`)

```
config-repo/
├── application.yml        shared by all services: Eureka URL, actuator endpoints, error messages
├── api-gateway.yml        port 8080 + the 4 routes
├── customer-service.yml   port 8081, MySQL login, order-service base URL
├── order-service.yml      port 9090, MongoDB URI
├── product-service.yml    port 8082, MySQL login
└── ai-service.yml         port 8083, MySQL login (ai_db), Ollama model, dataset location
```

The Config Server (`config_server/src/main/resources/application.yml`) points at this repo:

```yaml
spring:
  cloud:
    config:
      server:
        git:
          uri: https://github.com/AAU-CTBE-SiTE/EAD-Melika-Mohammed-ugr-4806-16.git
          default-label: lab10
          search-paths: config-repo
          clone-on-start: true
```

Each service's own `application.yml` keeps only two things, its name and where the Config Server is:

```yaml
spring:
  application:
    name: customer-service
  config:
    import: "configserver:http://localhost:8888"
```

Everything else (port, database login, Eureka URL) is pulled from Git at startup. Open `http://localhost:8888/customer-service/default` to see exactly what the Config Server sends.

Because the Config Server reads **GitHub**, a config change only counts after it is committed and pushed to `lab10`. Then restart the service, or `POST http://localhost:<service-port>/actuator/refresh`.

## The AI service

`ai_service` has one database and one dataset:

- **Dataset:** `ai_service/src/main/resources/dataset/customer_orders.csv`, with columns `order_id, customer_id, customer_name, product_name, quantity, price, order_date`.
- **Database:** MySQL `ai_db`, table `customer_orders`. `DatasetLoader` copies the CSV into it the first time the service starts (it skips the load if the table already has rows).

For each question, `AiQaService` reads all orders from `ai_db`, groups them by customer with the order count already worked out, and sends that text plus the question to Ollama through Spring AI's `ChatClient`. Temperature is 0, and the system prompt tells the model to answer only from that data. The counts are done in Java, not by the model, because small models miscount.

`GET /api/ai/context` shows the exact text the model receives, for example:

```
Customer 102 (Meron Tadesse) - number of orders: 2, total spent: 697600.00 ETB
  - order 4: Samsung 29 (quantity 29, unit price 24000.00 ETB, date 2026-11-03)
  - order 5: Mouse 2 (quantity 2, unit price 800.00 ETB, date 2026-11-12)
```

| Endpoint (through the gateway) | What it does |
|---|---|
| `POST /api/ai/ask` with `{ "question": "..." }` | asks the AI |
| `GET /api/ai/ask?question=...` | same, question in the URL |
| `GET /api/ai/orders` | all dataset rows in `ai_db` |
| `GET /api/ai/orders/customer/{id}` | one customer's rows, to check an answer |
| `GET /api/ai/context` | the data text the AI gets |

## How to run

1. **MySQL** on 3306 and **MongoDB** on 27017. The databases are created on first use. The MySQL password is in `config-repo/*.yml`; change it there if yours is different, then commit and push.
2. **Ollama**: install it from https://ollama.com, then in a terminal:
   ```
   ollama pull llama3.2
   ```
   Ollama then serves on `http://localhost:11434` (run `ollama serve` if it isn't already running).
3. **Push this branch first.** The Config Server reads `config-repo/` from GitHub, branch `lab10`.
4. Open the root folder in IntelliJ (the root `pom.xml` imports all 7 apps) and start them **in this order**, waiting for each to finish starting:
   1. `ConfigServerApplication` (8888)
   2. `EurekaServerApplication` (8761)
   3. `OrderServiceApplication`, `CustomerServiceApplication`, `ProductServiceApplication`, `AiServiceApplication`
   4. `ApiGatewayApplication` (8080)
5. Open `http://localhost:8761`. Under "Instances currently registered" you should see `API-GATEWAY`, `CUSTOMER-SERVICE`, `ORDER-SERVICE`, `PRODUCT-SERVICE` and `AI-SERVICE`. Give the gateway about 30 seconds after the last service registers before testing.

The Config Server has to be running before any other service starts, because each service stops at startup if it can't reach it.

**Testing before you push (optional):** run the Config Server with the `native` profile (IntelliJ → Edit Configurations → Active profiles: `native`). It then reads `../config-repo` from your disk instead of GitHub.

## Testing in Postman

Import `lab10.postman_collection.json`. Every request goes through the gateway (`{{gateway}}` = `http://localhost:8080`).

| Folder | Requests |
|---|---|
| 0. Infrastructure | config from the Config Server, Eureka registry, gateway routes |
| 1. Customer Service | save customer (stores `{{customerId}}`), get all, get by id |
| 2. Order Service | save two orders for that customer, get them |
| 3. Customer + orders | `GET /api/customers/{id}/orders` (customer-service calls order-service through Eureka) |
| 4. Product Service | CRUD on `/api/products` |
| 5. AI Q&A | dataset rows, context, and the questions below |

**Ask the AI** – `POST http://localhost:8080/api/ai/ask`

```json
{ "question": "How many orders does customer 101 order?" }
```

```json
{
  "question": "How many orders does customer 101 order?",
  "answer": "Customer 101 (Abebe Kebede) has placed 3 orders.",
  "model": "llama3.2"
}
```

```json
{ "question": "Who orders what?" }
```

The answer lists every customer, e.g. "Customer 101 has ordered Laptop 1, Phone 2, Headphones 1. Customer 102 has ordered Samsung 29, Mouse 2. …"

The model's wording changes from run to run; the numbers come from the dataset. Check any answer against `GET /api/ai/orders/customer/{id}`. On a laptop without a GPU the first question can take 20–60 seconds while Ollama loads the model.

## Project layout

```
lab10 (branch root)
├── pom.xml                       groups the 7 apps for IntelliJ / Maven
├── config-repo/                  the .yml configs the Config Server serves from Git
├── config_server/                @EnableConfigServer
├── eureka_server/                @EnableEurekaServer
├── api_gateway/                  spring-cloud-starter-gateway-server-webflux, routes in config-repo/api-gateway.yml
├── customer_service/             Lab 9 + config client + Eureka client
│   └── config/CustomerConfig.java   @LoadBalanced RestClient.Builder, base URL http://order-service
├── order_service/                Lab 9 + config client + Eureka client
├── product_service/              NEW: Product entity, CRUD, sample products on first start
├── ai_service/                   NEW
│   ├── config/DatasetLoader.java    CSV dataset -> ai_db.customer_orders
│   ├── service/AiQaService.java     builds the data text, asks Ollama via ChatClient
│   ├── controller/AiController.java /api/ai/ask, /api/ai/orders, /api/ai/context
│   └── resources/dataset/customer_orders.csv
└── lab10.postman_collection.json
```

Versions: Spring Boot 3.5.7 (same as Lab 9), Spring Cloud 2025.0.1, Spring AI 1.1.1, Java 17.

## Troubleshooting

- **Service won't start, "Could not locate PropertySource" / connection refused to 8888:** the Config Server isn't running, or `config-repo/` isn't pushed to `lab10` yet.
- **Gateway returns 503 "Unable to find instance":** the service isn't registered in Eureka yet. Check `http://localhost:8761` and wait a few seconds.
- **AI returns 503 "Could not get an answer from Ollama":** Ollama isn't running or the model isn't pulled. Run `ollama pull llama3.2`.
- **Want different dataset rows:** edit the CSV, then empty the table (`TRUNCATE TABLE ai_db.customer_orders;`) and restart `ai_service`.
