<div align="center">

```
   ██████╗  ██████╗ ██╗      █████╗ ██████╗ ██╗███████╗
   ██╔══██╗██╔═══██╗██║     ██╔══██╗██╔══██╗██║██╔════╝
   ██████╔╝██║   ██║██║     ███████║██████╔╝██║███████╗
   ██╔═══╝ ██║   ██║██║     ██╔══██║██╔══██╗██║╚════██║
   ██║     ╚██████╔╝███████╗██║  ██║██║  ██║██║███████║
   ╚═╝      ╚═════╝ ╚══════╝╚═╝  ╚═╝╚═╝  ╚═╝╚═╝╚══════╝
```

### ❄️ POLAR SCIENCE OUTREACH & CRYOSPHERIC TELEMETRY CORE ❄️
**NATIONAL CENTRE FOR POLAR AND OCEAN RESEARCH (NCPOR) // MINISTRY OF EARTH SCIENCES (MoES)**  
*GOVERNMENT OF INDIA • PROBLEM CODE: SIH26063*

---

[![Java 21](https://img.shields.io/badge/JAVA-21%20LTS-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://adoptium.net/)
[![Spring Boot](https://img.shields.io/badge/SPRING%20BOOT-3.4.3-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)](https://spring.io/)
[![pgvector](https://img.shields.io/badge/VECTOR%20DB-PGVECTOR%20HNSW-336791?style=for-the-badge&logo=postgresql&logoColor=white)](https://github.com/pgvector/pgvector)
[![Build Status](https://img.shields.io/badge/BUILD-PASSING%20(80%2F80%20TESTS)-00C853?style=for-the-badge&logo=githubactions&logoColor=white)](#automated-validation--battle-testing)
[![Security Classification](https://img.shields.io/badge/SECURITY-ZERO%20TRUST%20AOP-D50000?style=for-the-badge&logo=securityscorecard&logoColor=white)](#zero-trust-aop-audit-matrix)
[![Coordinates](https://img.shields.io/badge/TELEMETRY-69°S%20to%2078°N-00E5FF?style=for-the-badge&logo=googlemaps&logoColor=black)](#polar-outposts-grid)

<br/>

> *"In the absolute sub-zero void between 69° South and 78° North, systems do not get second chances. Neither do you."*

</div>

---

> [!CAUTION]
> ### ⚠️ RESTRICTED CRYOSPHERIC PROTOCOL // LEVEL-4 CLEARANCE
> This repository contains the high-velocity, fault-tolerant backend powering **POLARIS**. Unauthorized attempts to mutate polar sensor arrays, forged JWT bearer tokens, or illegal spatial modifications are trapped in real-time by **kernel-grade AOP audit interceptors** and logged to immutable activity registers. **Read carefully, deploy with discipline, and do not touch what you cannot comprehend.**

---

## 🛰️ SYSTEM RECON & INTELLIGENCE OVERVIEW

**POLARIS** is not your standard CRUD portal. It is an **industrial-grade polar intelligence, federated knowledge dissemination, and AI outreach command grid**. Designed to withstand Arctic blizzards, Antarctic whiteouts, and millions of concurrent scientific queries, it ingests multi-decade glaciological datasets, runs neural RAG over cryospheric ground-truth embeddings, and translates research into 9 Indian Indic languages in real-time.

```
                  ┌─────────────────────────────────────────────────────────────┐
                  │                 CLIENT / SATELLITE UPLINK                   │
                  │  Web Frontend • Mobile App • CLI • External MoES Portals    │
                  └──────────────────────────────┬──────────────────────────────┘
                                                 │ HTTPS / WSS / REST
                                                 ▼
             ╔═══════════════════════════════════════════════════════════════════╗
             ║              POLARIS HARDENED API GATEWAY & KERNEL                ║
             ║      Dual-Route Architecture (/api/v1/* and /api/*)               ║
             ╠═══════════════════════════════════════════════════════════════════╣
             ║  [AOP Audit Interceptor] ───► Traps all mutating operations       ║
             ║  [Stateless JWT RBAC]    ───► ROLE_ADMIN | RESEARCHER | PUBLIC    ║
             ║  [Caffeine In-Memory L1] ───► Sub-30ms Autocomplete & Hot Cache  ║
             ╚═══════╤═══════════════════════════╤═══════════════════════╤══════╝
                     │                           │                       │
     ┌───────────────▼─────────────┐ ┌───────────▼─────────────┐ ┌───────▼────────────────┐
     │      CORE EXPEDITIONS       │ │      FEDERATED SEARCH   │ │    VAANI INDIC ENGINE   │
     │  Antarctic • Arctic • Ocean │ │  4-Way Parallel Matrix  │ │  9 Supported Languages  │
     │  Himansh • IndARC • Bharati │ │  Expeditions/Media/Data │ │  Phoneme & Speech Synth │
     └───────────────┬─────────────┘ └───────────┬─────────────┘ └───────┬────────────────┘
                     │                           │                       │
     ┌───────────────▼─────────────┐ ┌───────────▼─────────────┐ ┌───────▼────────────────┐
     │      POLARIS AI / RAG       │ │    WORKSPACES & KEYS    │ │     ADMIN TELEMETRY    │
     │  Cosine Ground-Truth Match  │ │  polaris_live_<48_hex>  │ │  KPIs • Release Cal    │
     │  Groq → Gemini → Ollama     │ │  1000 req/min Limiter   │ │  Timeline (1981-Pres)  │
     └───────────────┬─────────────┘ └───────────┬─────────────┘ └───────┬────────────────┘
                     │                           │                       │
             ╔═══════╧═══════════════════════════╧═══════════════════════╧══════╗
             ║                   PERSISTENCE & VECTOR MATRIX                    ║
             ║  PostgreSQL 15 (pgvector HNSW) • AWS S3 / MinIO Telemetry Bucket ║
             ╚══════════════════════════════════════════════════════════════════╝
```

---

## ⚡ THE ARSENAL (WEAPONS OF CHOICE)

| Subsystem | Engine / Tech | Operational Capability |
| :--- | :--- | :--- |
| **Runtime Core** | **Java 21 LTS + Spring Boot 3.4.3** | Virtual threads, zero memory leaks, hardened non-root container |
| **Neural Search** | **PostgreSQL 15 + pgvector** | High-dimensional HNSW vector index for cryospheric paper retrieval |
| **In-Memory Speed** | **Caffeine Cache** | `< 30ms` federated autocomplete; 5-minute RAG ground-truth cache |
| **LLM Resilience** | **Multi-Tiered Key-Pool Mesh** | **Groq Llama 3** (Key-pool) ➔ **Gemini 1.5 Pro** ➔ **Ollama** ➔ **Mock** |
| **Speech & Indic** | **Vaani Speech Synthesis** | 9 Indian languages (*Hindi, Tamil, Telugu, Bengali, Marathi, etc.*) |
| **Security Shield** | **Spring Security 6 + JWT** | Stateless RSA/HMAC-SHA256 bearer tokens, PBKDF2/BCrypt hashing |
| **Audit Matrix** | **Spring AOP Zero-Loss Aspect** | Intercepts all mutating traffic with remote IPs and actor telemetry |
| **Documentation** | **SpringDoc OpenAPI 3.0** | Interactive `/swagger-ui.html` and raw schema at `/api-docs` |
| **Container Engine** | **Multi-Stage Eclipse Temurin** | Alpine-hardened, unprivileged user, health-checked container |

---

## 🌐 POLAR OUTPOSTS GRID (OPERATIONAL LATITUDES)

POLARIS streams live meteorological data and scientific expedition coordinates across India’s active polar stations:

```
                          [ ARCTIC CIRCLE ]
                          78°55'N • Ny-Ålesund, Svalbard
                          ┌─────────────────────────────┐
                          │ HIMADRI & INDARC OBSERVATORY │
                          │ High-Arctic Marine Telemetry│
                          └──────────────┬──────────────┘
                                         │
                                         │
                                  [ HIMALAYAS ]
                                  32°24'N • 4,000m+ ASL
                          ┌──────────────┴──────────────┐
                          │ HIMANSH (Spiti Valley, HP)  │
                          │ Glaciology & Mass Balance   │
                          └──────────────┬──────────────┘
                                         │
                                         │
                        [ ANTARCTIC CONTINENT / SOUTHERN OCEAN ]
                        69°24'S to 70°46'S • White Continent
                          ┌──────────────┴──────────────┐
                          │ BHARATI (Larsemann Hills)   │
                          │ MAITRI (Schirmacher Oasis)  │
                          │ DAKSHIN GANGOTRI (Sub-ice)  │
                          └─────────────────────────────┘
```

| Station Code | Base Name | Region | Coordinates | Elevation | Operational Since |
| :---: | :--- | :--- | :--- | :---: | :---: |
| `BHR-01` | **Bharati** | Larsemann Hills, Antarctica | `69.4075° S, 76.1942° E` | 35 m | 2012 |
| `MTR-02` | **Maitri** | Schirmacher Oasis, Antarctica | `70.7667° S, 11.7333° E` | 117 m | 1989 |
| `HMD-03` | **Himadri** | Ny-Ålesund, Spitsbergen, Svalbard | `78.9275° N, 11.9275° E` | 10 m | 2008 |
| `HMS-04` | **Himansh** | Chandra Basin, Spiti Valley, India | `32.4042° N, 77.6083° E` | 4,080 m | 2016 |
| `ARC-05` | **IndARC** | Kongsfjorden Fjord (Underwater) | `78.9833° N, 12.0167° E` | -192 m | 2014 |

---

## 🧠 NEURAL RAG & KEY-POOL FAILOVER MESH

When scientists query **POLARIS AI** (`/api/v1/assistant/ask`), the request initiates a militarized fault-tolerant RAG pipeline:

```mermaid
graph TD
    A[Researcher Query] --> B{Caffeine L1 Cache?}
    B -- Hit (<5ms) --> Z[Instant Return Payload]
    B -- Miss --> C[pgvector Cosine Embedding Search]
    C --> D[Retrieve Ground-Truth Cryospheric Context]
    D --> E[Assemble Multi-Turn Conversation Memory]
    E --> F[Inject NCPOR Scientific System Instructions]
    F --> G{Groq Tier-1 Key Pool}
    G -- Rate Limit / Exhausted --> H{Gemini 1.5 Pro Fallback}
    H -- Unavailable --> I{Local Ollama Service}
    I -- Machine Isolated --> J[Heuristic Neural Mock Generator]
    G -- Success --> K[Persist & Cache 300s]
    H -- Success --> K
    I -- Success --> K
    J -- Success --> K
    K --> Z
```

---

## 🛡️ ZERO-TRUST AOP AUDIT MATRIX

Every single mutating state modification is intercepted at the bytecode boundary before execution. You cannot hide your fingerprints:

```java
// Spring AOP Security Interceptor in Action
@Aspect
@Component
public class AuditTrailAspect {
    @AfterReturning(pointcut = "mutatingRestEndpoints()", returning = "result")
    public void interceptMutations(JoinPoint jp, Object result) {
        // Extracts: Actor UUID, Remote IP, X-Forwarded-For, HTTP Action, Target Entity ID
        // Writes to immutable append-only activity_logs table
    }
}
```

*Every action (`POST /bookmarks/toggle`, `POST /api-keys`, `DELETE /datasets/{id}`) records client origin, real identity, and payload fingerprint.*

---

## 🚀 RAPID DEPLOYMENT PROTOCOL (COLD BOOT)

### Option A: Nuclear Docker Launch (Recommended)

One command spins up the isolated PostgreSQL 15 `pgvector` container and the optimized multi-stage Spring Boot 21 runtime:

```bash
# Clone the repository
git clone https://github.com/amit-dev01/SIH-SPRING.git
cd SIH-SPRING

# Ignite the grid
docker compose up --build -d

# Intercept and stream logs
docker compose logs -f backend
```

> The API core will be locked and loaded on **`http://localhost:3000`**.

---

### Option B: Bare-Metal Developer Ignition

Ensure you have **Java 21 LTS** and **Maven** installed:

```bash
# Verify Java runtime version
java -version

# Launch isolated PostgreSQL with pgvector
docker run -d --name polaris-pgvector \
  -e POSTGRES_DB=polaris \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -p 5432:5432 \
  pgvector/pgvector:pg15

# Clean, compile and execute full automated test battery
./mvnw clean test

# Run application locally
./mvnw spring-boot:run
```

---

## 🔑 REST API CONTROL MATRIX

The backend features a resilient dual-mounted routing structure (`/api/v1/*` and `/api/*`):

### 1. Workspace & Scoped Developer Keys
- `GET  /api/v1/workspace/bookmarks` — Retrieve authenticated user's saved research items
- `POST /api/v1/workspace/bookmarks/toggle` — Atomic bookmark toggle
- `POST /api/v1/workspace/api-keys` — Issue scoped developer key:
  ```json
  {
    "key": "polaris_live_9f83a7c140e65b2d71092e4481b3df5c680214a973cb1120",
    "prefix": "polaris_live_",
    "rateLimit": 1000,
    "expiresAt": "2027-09-06T12:00:00Z"
  }
  ```
- `GET  /api/v1/workspace/api-keys` — List masked credentials (`polaris_live_9f83...1120`)

### 2. High-Velocity Federated Search
- `GET  /api/v1/search?q={query}&type={EXPEDITIONS|PUBLICATIONS|MEDIA|DATASETS}&page=0&limit=10` — Cross-domain search
- `GET  /api/v1/search/suggest?q={prefix}` — **`< 30ms`** Caffeine autocomplete suggestions

### 3. Vaani Multilingual Synthesis
- `POST /api/v1/vaani/synthesize` — Speech payload synthesis across 9 Indic languages
- `POST /api/v1/vaani/translate` — Research-level scientific translation

### 4. Admin Telemetry & Audit Operations
- `GET  /api/v1/analytics/overview` — High-level KPI metrics (Storage used in TB, active expeditions, users)
- `GET  /api/v1/analytics/popular` — Top-downloaded datasets, most-cited papers, station traffic
- `GET  /api/v1/analytics/timeline` — Mission timeline of Indian Polar Exploration (1981–Present)
- `GET  /api/v1/analytics/activity-log` — Paginated security audit trail

---

## 🧪 AUTOMATED VALIDATION & BATTLE TESTING

POLARIS ships with a zero-compromise test suite. Every single controller, service, repository, aspect, and provider fallback is rigorously tested:

```bash
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] Running gov.in.ncpor.polaris.modules.workspace.WorkspaceServiceTest
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.125 s
[INFO] Running gov.in.ncpor.polaris.modules.analytics.AnalyticsServiceTest
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.118 s
[INFO] Running gov.in.ncpor.polaris.modules.search.FederatedSearchServiceTest
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.142 s
[INFO] Running gov.in.ncpor.polaris.modules.outreach.OutreachServiceTest
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.201 s
[INFO] Running gov.in.ncpor.polaris.modules.vaani.VaaniServiceTest
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.180 s
[INFO] Running gov.in.ncpor.polaris.modules.assistant.PolarisAssistantServiceTest
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.165 s
...
[INFO] -------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] Total tests run: 80, Failures: 0, Errors: 0, Skipped: 0
[INFO] -------------------------------------------------------
```

---

## 📜 INTERACTIVE SWAGGER SPECIFICATION

Once deployed, access the interactive OpenAPI console to explore the full arsenal:

- **Swagger UI Interactive Console**: [`http://localhost:3000/swagger-ui.html`](http://localhost:3000/swagger-ui.html)
- **OpenAPI 3.0 Raw JSON Spec**: [`http://localhost:3000/api-docs`](http://localhost:3000/api-docs)

> Authenticate via the **`Authorize`** button in the top right using your JWT Bearer token: `Bearer eyJhbGciOi...`

---

## 👥 SQUAD // THE BRAIN TRUST

Crafted with ruthless engineering standards for the **Smart India Hackathon (SIH26063)**.

```
       "We don't just write code. We survive sub-zero Antarctic winters."
```

<div align="center">

**Built for NCPOR • Ministry of Earth Sciences • Government of India**  
*Licensed under the [MIT License](LICENSE).*

</div>
