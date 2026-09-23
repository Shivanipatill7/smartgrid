# PS041: Enterprise Smart Grid Energy Telemetry & Anomaly Monitoring System
## College Review 1 — Complete Demonstration & Viva Defense Guide
**Organization:** GridPulse Energy Analytics  
**Runtime:** Java 25 (LTS) | Spring Boot 4.1.1 | Spring Cloud 2025.1.0 | PostgreSQL 18  

---

## 1. Review 1 Evaluation Rubric Mapping

| Rubric Area | Implementation in GridPulse | Where to Demonstrate |
| :--- | :--- | :--- |
| **1. Problem Analysis & Architecture** | Transition from monolithic meter data collection to distributed, fault-tolerant microservices. Each microservice handles an isolated domain (Identity, Meter Telemetry, Analytics, Anomaly Alerts). | System Architecture Diagram & PostgreSQL Schema |
| **2. Service Discovery** | Centralized Netflix Eureka Discovery Server on port `9000`. Dynamic heartbeat registration (`UP_5_`), zero hardcoded IP addresses or ports. | Eureka Dashboard (`http://localhost:9000`) |
| **3. JWT Authentication & Security** | BCrypt password hashing (`$2a$10$...`), HMAC-SHA512 digitally signed JWT tokens, role claims (`USER`, `ADMIN`), 24-hour expiration. | `POST /auth/register` & `POST /auth/login` |
| **4. API Gateway & Centralized Security** | Single-entry reverse proxy on port `8000` with Eureka load balancing (`lb://`). Intercepts requests, validates tokens, enforces 401 Unauthorized for missing/invalid tokens, and 403 Forbidden for role violations. | Gateway Filter tests (`/meters`, `/usage`, `/alerts`) |
| **5. Inter-Service Communication & Analytics** | Declarative REST client (`@EnableFeignClients`, `@FeignClient(name="METER-SERVICE")`) computing rolling consumption aggregates without exposing internal service ports. | `GET /usage/{meterId}/summary` |

---

## 2. Active Microservices & Port Matrix

| Service Name | Port | Database | Primary Responsibility |
| :--- | :---: | :---: | :--- |
| **EUREKA-SERVER** | `9000` | None | Dynamic Service Registry & Heartbeat Monitor |
| **API-GATEWAY** | `8000` | None | Unified Entry Point, Route Dispatcher & JWT RBAC Filter |
| **AUTH-SERVICE** | `8081` | PostgreSQL (`users`) | BCrypt Registration, Login & JWT Issuance |
| **METER-SERVICE** | `8082` | PostgreSQL (`meters`, `meter_readings`) | Smart Meter Management & Telemetry Ingestion |
| **USAGE-SERVICE** | `8083` | None (Calls `METER-SERVICE`) | OpenFeign Analytics (Daily, Weekly, Monthly, Summary) |
| **ALERT-SERVICE** | `8084` | PostgreSQL (`alerts`) | Threshold Anomaly Detection & Incident Resolution |

---

## 3. How to Import the Postman Collection

1. Open **Postman**.
2. Click the **Import** button (top-left).
3. Select the file: `c:\smartgrid\GridPulse_Review1_Postman_Collection.json`.
4. The collection **PS041: Smart Grid - Review 1 Demo Collection** will appear with 6 organized folders.
5. In Postman, when you run **2.1 Register** or **2.3 Login**, the test script automatically extracts `token` and sets `{{user_token}}` or `{{admin_token}}` collection variables for subsequent requests!

---

## 4. Live Demonstration Step-by-Step Sequence

### Step 1: Prove Service Discovery in Eureka Dashboard
* **Action:** Open your browser and navigate to:
  ```
  http://localhost:9000
  ```
* **What to Show Evaluator:**
  * Under **"Instances currently registered with Eureka"**, point out all 5 microservices:
    * `ALERT-SERVICE` on port `8084` (Status: `UP`)
    * `API-GATEWAY` on port `8000` (Status: `UP`)
    * `AUTH-SERVICE` on port `8081` (Status: `UP`)
    * `METER-SERVICE` on port `8082` (Status: `UP`)
    * `USAGE-SERVICE` on port `8083` (Status: `UP`)
  * Highlight that services register using their application name, enabling dynamic load-balancing without hardcoded IP addresses.

---

### Step 2: User & Administrator Registration (Auth Service)
* **Endpoint:** `POST http://localhost:8000/auth/register`
* **Demo Case A: Register Standard User (`USER` role)**
  ```json
  {
    "username": "student_user",
    "email": "student@gridpulse.edu",
    "password": "password123",
    "role": "USER"
  }
  ```
  * **Expected Response:** `HTTP 200 OK`
  * Returns user profile and generated Bearer token with `"role": "USER"`.
* **Demo Case B: Register Administrator (`ADMIN` role)**
  ```json
  {
    "username": "faculty_admin",
    "email": "faculty@gridpulse.edu",
    "password": "admin123",
    "role": "ADMIN"
  }
  ```
  * **Expected Response:** `HTTP 200 OK`
  * Returns admin profile and generated Bearer token with `"role": "ADMIN"`.
* **Database Verification (Optional talking point):**
  * Show that in PostgreSQL `users` table, the password is encrypted with BCrypt (e.g., `$2a$10$eU9...`), ensuring raw passwords are never saved.

---

### Step 3: Gateway Security & Role-Based Authorization Enforcement

Demonstrate how the API Gateway protects enterprise endpoints:

#### Test 3.1: Missing Token Check
* **Request:** `GET http://localhost:8000/meters` (No Authorization header)
* **Expected Result:** `HTTP 401 Unauthorized`
* **Response Body:**
  ```json
  {
    "status": 401,
    "error": "Unauthorized: Missing or invalid Authorization header. A valid Bearer token is required."
  }
  ```

#### Test 3.2: Tampered / Invalid Token Check
* **Request:** `GET http://localhost:8000/meters` with `Authorization: Bearer invalid_or_expired_jwt`
* **Expected Result:** `HTTP 401 Unauthorized`
* **Response Body:**
  ```json
  {
    "status": 401,
    "error": "Unauthorized: Invalid or expired JWT token."
  }
  ```

#### Test 3.3: Role-Based Access Control (403 Forbidden)
* **Action:** Attempt to create/register a new smart meter using `student_user`'s token (`USER` role):
* **Request:** `POST http://localhost:8000/meters`
* **Headers:** `Authorization: Bearer <student_user_token>`
* **Payload:**
  ```json
  {
    "meterNumber": "M900",
    "location": "Unauthorized Sector",
    "owner": "Student",
    "status": "ACTIVE"
  }
  ```
* **Expected Result:** `HTTP 403 Forbidden`
* **Response Body:**
  ```json
  {
    "status": 403,
    "error": "Forbidden: ADMIN role required to register smart meters. Current role: USER"
  }
  ```

#### Test 3.4: Admin Authorized Meter Creation (201 Created)
* **Action:** Register the same meter using `faculty_admin`'s token (`ADMIN` role):
* **Request:** `POST http://localhost:8000/meters`
* **Headers:** `Authorization: Bearer <faculty_admin_token>`
* **Payload:**
  ```json
  {
    "meterNumber": "M601",
    "location": "Substation Delta",
    "owner": "GridPulse Infrastructure",
    "status": "ACTIVE"
  }
  ```
* **Expected Result:** `HTTP 201 Created`
* **Response Body:**
  ```json
  {
    "id": 7,
    "meterNumber": "M601",
    "location": "Substation Delta",
    "owner": "GridPulse Infrastructure",
    "status": "ACTIVE"
  }
  ```

---

### Step 4: Smart Meter Telemetry Ingestion
* **Endpoint:** `POST http://localhost:8000/meters/1/readings`
* **Headers:** `Authorization: Bearer <token>`
* **Payload:**
  ```json
  {
    "consumption": 52.40,
    "voltage": 230.1,
    "current": 13.2,
    "powerFactor": 0.94
  }
  ```
* **Expected Result:** `HTTP 200 OK`
* Confirms real-time telemetry storage into `meter_readings` table.

---

### Step 5: Inter-Service Communication via OpenFeign (Usage Analytics)
* **Action:** Call UsageService through Gateway:
* **Endpoint:** `GET http://localhost:8000/usage/1/summary`
* **Headers:** `Authorization: Bearer <token>`
* **Expected Result:** `HTTP 200 OK`
* **Response Body:**
  ```json
  {
    "meterId": 1,
    "totalReadings": 3,
    "totalConsumptionKWh": 142.95,
    "averageConsumptionKWh": 47.65,
    "peakConsumptionKWh": 52.40,
    "minConsumptionKWh": 42.10,
    "estimatedCost": 21.44
  }
  ```
* **What to Explain to Evaluator:**
  * Client sends request to `API-GATEWAY` (:8000).
  * Gateway routes `/usage/**` to `USAGE-SERVICE` (:8083) via Eureka.
  * `UsageService` uses declarative `@FeignClient(name = "METER-SERVICE")` to fetch readings dynamically from `METER-SERVICE` (:8082).
  * UsageService processes mathematical statistics in memory and returns aggregated energy insights.

---

### Step 6: Anomaly Alerting & Administrative Resolution
* **Endpoint 1 (Report Anomaly):** `POST http://localhost:8000/alerts`
* **Payload:**
  ```json
  {
    "meterId": 1,
    "threshold": 50.00,
    "actualConsumption": 78.50,
    "message": "Critical Overload: Meter 1 exceeded safety threshold of 50.0 kWh!"
  }
  ```
* **Expected Result:** `HTTP 200 OK` (Alert status is `OPEN`).

* **Endpoint 2 (Admin Resolves Anomaly):** `PUT http://localhost:8000/alerts/1/resolve`
* **With USER Token:** Returns `HTTP 403 Forbidden` (`ADMIN role required to resolve system alerts`).
* **With ADMIN Token:** Returns `HTTP 200 OK` with `"status": "RESOLVED"`.

---

## 5. College Viva Defense & Technical Questions

### Q1: Why use Spring Cloud Gateway MVC instead of Spring Cloud Gateway WebFlux?
> **Answer:** In modern Spring Boot 3 & 4 ecosystems, `spring-cloud-starter-gateway-server-webmvc` runs on the standard Servlet stack (Apache Tomcat) using virtual threads (Java 21/25). This avoids the debugging complexity and thread-local pitfalls of Netty reactive streams while delivering enterprise throughput and seamless compatibility with standard `OncePerRequestFilter` filters and JDBC/JPA connections.

### Q2: How does Service Discovery eliminate hardcoded configuration?
> **Answer:** Rather than hardcoding `http://192.168.1.10:8082`, services register an identifier (e.g., `METER-SERVICE`) with Eureka upon startup. The API Gateway and OpenFeign clients resolve this logical name via `lb://METER-SERVICE`. If multiple instances spin up on different ports, Spring Cloud LoadBalancer distributes traffic evenly across healthy nodes.

### Q3: How is password security guaranteed?
> **Answer:** We use Spring Security's `BCryptPasswordEncoder` with a default cost factor of 10. Passwords undergo cryptographic salt generation and adaptive one-way hashing before writing to PostgreSQL. Even with direct database access, raw passwords cannot be reverse-engineered.

### Q4: Why is JWT signature validation centralized at the API Gateway?
> **Answer:** Centralizing security at the Gateway follows the **API Gateway Pattern**. It ensures that unauthenticated or malicious requests are rejected at the edge before consuming memory or bandwidth on downstream microservices. Downstream microservices can trust authenticated requests and focus on core domain logic.
