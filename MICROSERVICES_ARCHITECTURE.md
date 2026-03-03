# KidneyLand Microservices Architecture

This document describes the full microservices setup: **Discovery (Eureka)**, **Config Server**, **API Gateway** with load balancing, and **multiple instances of Collaboration-Service**.

## Architecture Overview

```
                    +------------------+
                    |   Config Server  |
                    |   (port 8888)    |
                    +--------+---------+
                             |
          +------------------+------------------+
          |                  |                  |
          v                  v                  v
+------------------+ +------------------+ +------------------+
| Discovery        | | Gateway          | | Collaboration    |
| (Eureka)         | | (port 8080)      | | Instance 1       |
| (port 8761)      | | Load Balancer    | | (port 8085)      |
+------------------+ +------------------+ +------------------+
          ^                  |                  ^
          |                  |                  |
          +------------------+------------------+
                             |
                    +--------+---------+
                    | Collaboration   |
                    | Instance 2      |
                    | (port 8086)     |
                    +-----------------+
                             |
                    +--------+---------+
                    | Collaboration   |
                    | Instance 3      |
                    | (port 8087)     |
                    +-----------------+
```

## Services

| Service | Port | Description |
|---------|------|-------------|
| **Config Server** | 8888 | Centralized configuration for all microservices |
| **Discovery (Eureka)** | 8761 | Service discovery and registration |
| **API Gateway** | 8080 | Single entry point, routing, load balancing |
| **Collaboration-Service** | 8085, 8086, 8087 | Multiple instances for high availability |

## Startup Order

1. **Config Server** – Must start first; other services fetch config from it.
2. **Discovery (Eureka)** – Service registry.
3. **API Gateway** – Registers with Eureka and routes traffic.
4. **Collaboration-Service** – Run multiple instances (ports 8085, 8086, 8087).

## Running the Stack

### Option 1: PowerShell script (Windows)

```powershell
.\run-all.ps1
```

Starts all services in separate windows. Wait ~60 seconds for full startup.

### Option 2: Manual start (recommended for development)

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

**Terminal 4 – Collaboration Instance 1**
```bash
cd Collaboration-Service
mvn spring-boot:run -- -Dspring-boot.run.arguments="--server.port=8085"
```

**Terminal 5 – Collaboration Instance 2**
```bash
cd Collaboration-Service
mvn spring-boot:run -- -Dspring-boot.run.arguments="--server.port=8086"
```

**Terminal 6 – Collaboration Instance 3**
```bash
cd Collaboration-Service
mvn spring-boot:run -- -Dspring-boot.run.arguments="--server.port=8087"
```

### Option 3: Using profiles (Config Server)

Instance-specific configs use profiles (`instance2`, `instance3`):

```bash
# Instance 2 (port 8086)
mvn spring-boot:run -Dspring-boot.run.profiles=instance2

# Instance 3 (port 8087)
mvn spring-boot:run -Dspring-boot.run.profiles=instance3
```

## URLs

- **Eureka Dashboard**: http://localhost:8761  
- **Config Server**: http://localhost:8888  
- **API Gateway**: http://localhost:8080  
- **Collaboration API (via Gateway)**: http://localhost:8080/collaboration-service/api/...

## Load Balancing

The Gateway uses Spring Cloud LoadBalancer with `lb://collaboration-service`. Requests to `/collaboration-service/**` are distributed across all registered instances in a round-robin fashion.

## Configuration

- Config files are in `Config-Service/src/main/resources/config-repo/`.
- Each service has `bootstrap.properties` pointing to the Config Server.
- Config Server uses the native backend (no Git required for local dev).

## Adding More Instances

To run another Collaboration-Service instance on a different port:

```bash
mvn spring-boot:run -- -Dspring-boot.run.arguments="--server.port=8088"
```

It will register with Eureka and be included in load balancing automatically.
