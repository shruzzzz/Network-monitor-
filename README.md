# Cloud-Based Network Monitoring System

A Spring Boot backend that simulates a fleet of network devices (routers,
switches, servers, firewalls, access points, load balancers), continuously
generates realistic telemetry for them, stores everything in MySQL, raises
alerts when thresholds are crossed, and exposes it all through a secured
REST API with JWT-based multi-user login.

## Features

- **REST APIs** for auth, devices, stats, and alerts
- **Multi-user login** — register/login with JWT tokens, BCrypt-hashed passwords, role-based (`ROLE_ADMIN` / `ROLE_USER`)
- **Simulated devices** — a background scheduled job generates bandwidth, latency, packet loss, CPU, and memory readings for every device every 15 seconds
- **Automatic alerting** — thresholds trigger alerts (high latency, packet loss, high CPU/memory, low bandwidth, device offline), with duplicate suppression
- **Logs + alert history** — every reading and every alert is persisted and queryable
- **Dockerized** — `docker-compose up` gets you the app + MySQL running together
- **Sample data** — pre-loaded via `data.sql`: 3 users, 6 devices, historical stats, and a mix of active/resolved alerts

## Tech Stack

- Java 17, Spring Boot 3.2.5
- Spring Web, Spring Data JPA, Spring Security
- MySQL 8
- JWT (jjwt)
- Lombok
- Docker / Docker Compose

## Project Structure

```
network-monitor/
├── src/main/java/com/networkmonitor/
│   ├── NetworkMonitorApplication.java
│   ├── config/          # Security config, user details service, exception handler
│   ├── controller/       # REST controllers
│   ├── dto/               # Request/response DTOs
│   ├── model/             # JPA entities (User, Device, NetworkStat, Alert)
│   ├── repository/        # Spring Data JPA repositories
│   ├── security/          # JWT service + filter
│   └── service/            # Business logic + the device simulator
├── src/main/resources/
│   ├── application.properties
│   └── data.sql          # Sample seed data
├── Dockerfile
├── docker-compose.yml
└── pom.xml
```

```

This starts MySQL and the Spring Boot app together. The app waits for MySQL's
healthcheck before starting. Once up, the API is available at
`http://localhost:8080`.

To stop:
```bash
docker compose down        # keep the mysql volume (data persists)
docker compose down -v     # also remove the mysql volume
```
 Sample Users (seeded by data.sql)

| Username   | Password       | Role         |
|------------|----------------|--------------|
| `admin`    | `admin123`     | ROLE_ADMIN   |
| `jdoe`     | `user123`      | ROLE_USER    |
| `operator` | `operator123`  | ROLE_USER    |


All endpoints except `/api/auth/**` require a JWT in the `Authorization: Bearer <token>` header.

 Auth

| Method | Endpoint             | Description          |
|--------|-----------------------|----------------------|
| POST   | `/api/auth/register`  | Create a new user     |
| POST   | `/api/auth/login`     | Log in, get a JWT      |

**Register**
```json
POST /api/auth/register
{
  "username": "alice",
  "password": "secret123",
  "email": "alice@example.com"
}
```

**Login**
```json
POST /api/auth/login
{
  "username": "admin",
  "password": "admin123"
}
```
Response:
```json
{
  "token": "eyJhbGciOi...",
  "tokenType": "Bearer",
  "username": "admin",
  "role": "ROLE_ADMIN"
}

 Devices

| Method | Endpoint             | Description          |
|--------|-----------------------|----------------------|
| GET    | `/api/devices`         | List all devices      |
| GET    | `/api/devices/{id}`    | Get one device         |
| POST   | `/api/devices`         | Register a new device  |
| PUT    | `/api/devices/{id}`    | Update a device         |
| DELETE | `/api/devices/{id}`    | Remove a device         |

Create device
```json
POST /api/devices
{
  "name": "Branch Router 2",
  "ipAddress": "10.0.9.1",
  "deviceType": "ROUTER",
  "location": "Branch Office"
}
```
`deviceType` is one of: `ROUTER`, `SWITCH`, `SERVER`, `FIREWALL`, `ACCESS_POINT`, `LOAD_BALANCER`.

### Stats (network telemetry / logs)

| Method | Endpoint                             | Description                          |
|--------|----------------------------------------|---------------------------------------|
| GET    | `/api/stats`                            | All stats (raw log)                    |
| GET    | `/api/stats/device/{deviceId}`          | Last 50 readings for a device           |
| GET    | `/api/stats/device/{deviceId}/latest`   | Most recent reading for a device         |

## How the Simulator Works

Every `simulator.interval-ms` milliseconds (default 15s), `DeviceSimulatorService`
loops over every device in the database and:

1. Generates a randomized bandwidth / latency / packet-loss / CPU / memory reading
2. Saves it as a `NetworkStat` row (this is your log history)
3. Compares the reading against thresholds (latency > 150ms, packet loss > 5%,
   CPU > 85%, memory > 90%, bandwidth < 5 Mbps) and raises an `Alert` if crossed
   — but only if there isn't already an unresolved alert of that same type for
   that device, to avoid alert spam
4. Occasionally flips a device offline/online at random, to simulate real-world flakiness



