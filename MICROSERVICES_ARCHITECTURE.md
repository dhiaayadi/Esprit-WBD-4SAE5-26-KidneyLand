# KidneyLand Microservices Architecture

This document describes the full microservices setup: **Discovery (Eureka)**, **Config Server**, **API Gateway** with load balancing, **User-Service** (with optional second instance), and **multiple instances of Collaboration-Service**.

## Architecture Overview

```
                    +------------------+
                    |   Config Server  |
                    |   (port 8888)    |
                    |  → Eureka        |
                    +--------+---------+
                             |
          +------------------+------------------+
          |                  |                  |
          v                  v                  v
+------------------+ +------------------+ +------------------+
| Discovery        | | Gateway          | | User-Service     |
| (Eureka)         | | (port 8080)      | | (8081, 8083)     |
| (port 8761)      | | Load Balancer    | | → Eureka         |
+------------------+ +------------------+ +------------------+
          ^                  |                  ^
          |                  |                  |
          +------------------+------------------+
                             |
                    +--------+---------+
                    | Collaboration    |
                    | (8085,8086,8087) |
                    +------------------+
```

All runtime services (Config, Gateway, User, Collaboration) **register with Eureka** so the registry shows **CONFIG-SERVICE**, **GATEWAY-SERVICE**, **USER-SERVICE**, and **COLLABORATION-SERVICE** (Eureka displays application names in uppercase). **Discovery** is the Eureka server itself; it does not appear as a separate “client” application in the same list.

## Services

| Service | Port(s) | Eureka name | Description |
|---------|---------|---------------|-------------|
| **Config Server** | 8888 | CONFIG-SERVICE | Centralized configuration; registers for visibility in the registry |
| **Discovery (Eureka)** | 8761 | — | Service registry (server) |
| **API Gateway** | 8080 | GATEWAY-SERVICE | Single entry point; `lb://` routes to User and Collaboration |
| **User-Service** | 8081 (+8083 2nd instance) | USER-SERVICE | User CRUD; MySQL; load-balanced via gateway `/users/**` |
| **Collaboration-Service** | 8085, 8086, 8087 | COLLABORATION-SERVICE | Comments & mentions; load-balanced via gateway |

## What you should see in Eureka (http://localhost:8761)

| Application | Typical instances |
|-------------|---------------------|
| CONFIG-SERVICE | 1 (port 8888) |
| GATEWAY-SERVICE | 1 (port 8080) |
| USER-SERVICE | 1 or 2 (ports 8081 / 8083 when using `user-service-2` in Docker) |
| COLLABORATION-SERVICE | 3 (ports 8085–8087) |

## Startup Order

1. **Config Server** – Must start first; other services fetch config from it. It will retry Eureka registration until Discovery is up.
2. **Discovery (Eureka)** – Service registry.
3. **API Gateway** – Registers with Eureka and routes traffic.
4. **User-Service** – Needs MySQL (Docker: `mysql` service); registers as `user-service`.
5. **Collaboration-Service** – Run multiple instances (ports 8085, 8086, 8087).

## Running the Stack

### Option 1: PowerShell script (Windows)

```powershell
.\run-all.ps1
```

Starts MySQL (via Docker when available), then all services in separate windows. Wait ~60 seconds for full startup.

### Option 2: Docker Compose

```powershell
docker compose build
docker compose up -d
```

### Option 3: Manual start (development)

**Terminal 1 – Config Server**

```bash
cd Config-Service
mvn spring-boot:run
```

**Terminal 2 – Discovery**

```bash
cd Discovery-Service
mvn spring-boot:run
```

**Terminal 3 – Gateway**

```bash
cd Gateway-Service
mvn spring-boot:run
```

**Terminal 4 – User-Service** (MySQL on `localhost:3307` if using Compose for DB only)

```bash
cd User-Service
mvn spring-boot:run
```

**Terminals 5–7 – Collaboration instances**

```bash
cd Collaboration-Service
mvn spring-boot:run -- -Dspring-boot.run.arguments="--server.port=8085"
# repeat for 8086 and 8087
```

## URLs

- **Eureka Dashboard**: http://localhost:8761  
- **Config Server**: http://localhost:8888  
- **API Gateway**: http://localhost:8080  
- **Users (via Gateway)**: http://localhost:8080/users  
- **Collaboration (via Gateway)**: http://localhost:8080/collaboration-service/api/...  
- **phpMyAdmin** (Docker): http://localhost:8084  

## Load Balancing

The Gateway uses Spring Cloud LoadBalancer:

- `lb://collaboration-service` — requests under `/collaboration-service/**` (with `StripPrefix=1`) hit Collaboration instances in round-robin.
- `lb://user-service` — requests under `/users/**` hit User-Service instances in round-robin.

## Configuration

- Config files are in `Config-Service/src/main/resources/config-repo/`.
- Services use **bootstrap** (or Config import) pointing at the Config Server.
- Config Server uses the **native** backend (`classpath:/config-repo`; no Git required for local dev).

## Adding More Instances

**Collaboration**

```bash
mvn spring-boot:run -- -Dspring-boot.run.arguments="--server.port=8088"
```

**User-Service** — second instance (Docker Compose already defines `user-service-2` on port 8083).

Any new instance registers with Eureka and is picked up by the gateway automatically.
