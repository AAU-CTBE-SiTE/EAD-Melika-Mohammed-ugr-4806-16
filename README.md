# Lab 11 – Spring Boot Actuator and Spring Boot Admin Server

`OrderService` saves orders in MongoDB and uses Actuator to report on itself: whether it is healthy, how much memory it uses, how many requests it has handled. `admin-server` is a separate app that reads those Actuator endpoints and shows them as a dashboard.

```
               Browser ──► admin-server :8888 (dashboard)
                              ▲          │
        registers at startup  │          │  reads /actuator/health, /info, /metrics ...
                              │          ▼
Postman ──►  OrderService :8081    customer_service :8080
                  │                        │
                  ▼                        ▼
          MongoDB orderdb          MySQL customer_db
```

| App | Folder | Port | Database |
|---|---|---|---|
| Admin Server | `admin-server` | 8888 | none |
| Order service | `OrderService` | 8081 | MongoDB `orderdb`, collection `orders` |
| Customer service (from Lab 9) | `customer_service` | 8080 | MySQL `customer_db` |

## How to run

1. Stop any Lab 10 apps that are still running. Lab 10's config server also uses port 8888, and its customer service uses 8081.
2. Start MongoDB (port 27017).
3. Run `AdminServerApplication` and wait until the console says `Started AdminServerApplication`.
4. Run `OrderServiceApplication`.
5. Open http://localhost:8888. `OrderService` appears as **UP** within a few seconds.

`customer_service` is optional, since the lab document's own run only uses the first two apps. To see a second service in the dashboard, start MySQL, put your MySQL password in `customer_service/src/main/resources/application.properties`, and run `CustomerServiceApplication`.

## Orders API (port 8081)

| Method | URL | What it does |
|---|---|---|
| POST | `/api/orders` | save an order |
| GET | `/api/orders/allorders` | all orders |
| GET | `/api/orders/customer/{customerId}` | one customer's orders |
| PUT | `/api/orders/{id}` | update an order |
| DELETE | `/api/orders/{id}` | delete an order (204, empty body) |

Body for POST and PUT:

```json
{ "customerId": 103, "product": "Macbook", "amount": 89.0 }
```

`lab11.postman_collection.json` has these requests and the Actuator ones below. Run "Save order - Macbook" before the update and delete requests, because it stores the new order's id in `{{orderId}}`.

## Actuator

The `spring-boot-starter-actuator` dependency adds the endpoints. Over HTTP only `health` is open by default, so `application.properties` opens the rest:

```properties
management.endpoints.web.exposure.include=*
management.endpoint.health.show-details=always
management.info.env.enabled=true
```

| URL (after `http://localhost:8081`) | Shows |
|---|---|
| `/actuator` | links to every endpoint |
| `/actuator/info` | the `info.*` lines from `application.properties` |
| `/actuator/health` | UP or DOWN, with disk space and MongoDB details |
| `/actuator/beans` | every Spring bean; search for `orderService` and `orderRepo` |
| `/actuator/metrics` | the names of all metrics |
| `/actuator/metrics/jvm.memory.used` | memory in use, in bytes |
| `/actuator/metrics/http.server.requests` | how many requests came in and how long they took |
| `/actuator/httpexchanges` | the last 100 requests |

The Admin Server has its own set at `http://localhost:8888/actuator`.

## Admin Server

`@EnableAdminServer` on the main class turns the app into the dashboard. A service joins it with the `spring-boot-admin-starter-client` dependency and one property:

```properties
spring.boot.admin.client.url=http://localhost:8888
```

On the **Wallboard** page, click the `OrderService` hexagon to open its pages:

| In the lab document | In the dashboard |
|---|---|
| Health, info, JVM memory | Insights > Details |
| Request metrics | Insights > Metrics, choose `http.server.requests`, then Add Metric |
| Beans, environment | Insights > Beans and Insights > Environment |
| HTTP traces | Web > HTTP Exchanges. Tick "exclude /actuator/**" to hide the dashboard's own calls |
| Logs | Logging > Loggers changes a log level, Logging > Logfile shows the log |
| Threads | Thread Dump |
| History (registered, up, offline) | Journal, in the top bar |

### When OrderService is down

Stop `OrderServiceApplication` in IntelliJ. Within about 20 seconds its hexagon on the Wallboard turns red with a "!", and the Journal gets a `STATUS_CHANGED` event. Start it again and it goes back to green.

To look into a problem while the service is running, open Logging > Loggers, set `org.springframework.web` to DEBUG, send a request from Postman, and read the new lines in Logging > Logfile.

## What differs from the lab document

- **Versions.** The document uses Spring Boot 3.3.0 with Admin client 3.2.1. That Spring Boot version brings Lombok 1.18.32, which doesn't support JDK 23. All three apps use Spring Boot 3.5.7 (same as Labs 9 and 10) and Spring Boot Admin 3.5.6 instead. `OrderService/pom.xml` also lists Lombok as an annotation processor, because JDK 23 no longer runs it by default.
- **Request traces.** Spring Boot 3 renamed `httptrace` to `httpexchanges`, and it stays off until the app has an `HttpExchangeRepository` bean. `HttpExchangesConfig` adds one.
- **Two extra properties in OrderService.** `spring.boot.admin.client.instance.service-base-url` registers the service as `localhost` instead of the PC's network name, and `logging.file.name` writes the log to a file so the dashboard can show it.
- **customer_service.** This is the Lab 9 version with Actuator and the Admin client added. It now calls OrderService on port 8081, and `OrderDto` has this lab's fields (`product`, `amount`).

## If something goes wrong

- **"Port 8888 was already in use"** (or 8081): a Lab 10 app is still running. Stop it in IntelliJ.
- **A POST hangs for 30 seconds, then returns 500:** MongoDB isn't running.
- **The dashboard says "No applications registered":** OrderService isn't running, or it started before the Admin Server. It tries again every 10 seconds.
- **"cannot find symbol ... setId":** Lombok didn't run. Reload the Maven project, then in Settings > Build, Execution, Deployment > Compiler > Annotation Processors tick "Enable annotation processing".
