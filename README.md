# Distributed Systems - Microservices Architecture Project

A complete microservices-based application built with Spring Boot, featuring authentication, user management, device management, and a React frontend. The system uses Docker Compose for orchestration, Traefik as an API Gateway, and PostgreSQL databases for data persistence.

## 🏗️ Architecture

This project implements a **microservices architecture** with the following components:

- **API Gateway (Traefik)**: Routes requests to appropriate microservices
- **Frontend (React + Nginx)**: Admin and Client dashboards
- **Auth Service**: Handles authentication, registration, and admin operations
- **User Service**: Manages user profiles and person data
- **Device Service**: Manages devices and user-device associations
- **PostgreSQL Databases**: Separate database for each microservice

See [ARCHITECTURE.md](./ARCHITECTURE.md) for detailed architecture diagram and endpoint documentation.

## 📋 Table of Contents

- [Features](#features)
- [Prerequisites](#prerequisites)
- [Project Structure](#project-structure)
- [Technology Stack](#technology-stack)
- [Getting Started](#getting-started)
- [API Endpoints](#api-endpoints)
- [Swagger Documentation](#swagger-documentation)
- [Docker Deployment](#docker-deployment)
- [Configuration](#configuration)
- [Testing](#testing)

## ✨ Features

### Core Requirements (5p minimum)
- ✅ **User Microservice**: CRUD operations for user profiles
- ✅ **Device Microservice**: CRUD operations for devices
- ✅ **Basic Authentication**: JWT-based authentication system
- ✅ **Frontend**: React application with CRUD on users and devices
- ✅ **Device-User Associations**: Link devices to users
- ✅ **Readme File**: Complete project documentation
- ✅ **Correct Answers**: Architecture and design decisions documented

### Bonus Features (Additional Points)
- ✅ **Authentication Microservice** (2p): Separate auth service with JWT
- ✅ **Frontend – Client & Admin Roles** (2p): Role-based dashboards
- ✅ **Swagger Documentation** (1p): Complete API documentation
- ✅ **Reverse Proxy** (10p): Traefik API Gateway
- ✅ **Docker Deployment** (10p): Full containerization
- ✅ **Deployment Diagram**: Architecture documentation

## 🛠️ Prerequisites

- **Docker** and **Docker Compose** installed
- **Java 21** (for local development)
- **Node.js 18+** and **npm** (for frontend development)
- **PostgreSQL** (optional, for local development without Docker)

## 📁 Project Structure

```
ds2025_spring_example/
├── auth/                    # Authentication Service
│   ├── src/main/java/org/example/
│   │   ├── controllers/     # AuthController, AdminController
│   │   ├── services/         # AuthService
│   │   ├── security/         # JWT, SecurityConfig
│   │   ├── config/           # WebClientConfig, OpenAPIConfig
│   │   └── handlers/         # Exception handlers
│   └── Dockerfile
│
├── user/                     # User Service
│   ├── src/main/java/com/example/demo/
│   │   ├── controllers/      # PersonController, UserInternalController
│   │   ├── services/         # PersonService
│   │   ├── config/           # OpenAPIConfig
│   │   └── handlers/         # Exception handlers
│   └── Dockerfile
│
├── device/                    # Device Service
│   ├── src/main/java/org/example/
│   │   ├── controllers/      # DeviceController, UserDeviceController
│   │   ├── services/         # DeviceService, UserDeviceService
│   │   ├── config/           # OpenAPIConfig
│   │   └── handlers/         # Exception handlers
│   └── Dockerfile
│
├── frontend-react/            # React Frontend
│   ├── src/
│   │   ├── pages/            # AdminDashboard, ClientDashboard
│   │   ├── components/       # Reusable components
│   │   └── App.jsx
│   └── package.json
│
├── docker-compose.yml         # Docker orchestration
├── traefik.yml               # Traefik configuration
├── dynamic/path.yml          # Traefik routing rules
├── nginx.conf               # Nginx configuration for frontend
├── ARCHITECTURE.md           # Architecture diagram and details
└── README.md                 # This file
```

## 🚀 Technology Stack

### Backend
- **Spring Boot 3.3.5**: Microservices framework
- **Spring Security**: Authentication and authorization
- **JWT (JSON Web Tokens)**: Token-based authentication
- **Spring WebFlux WebClient**: Inter-service communication
- **PostgreSQL**: Relational database
- **Hibernate/JPA**: ORM
- **Springdoc OpenAPI (Swagger)**: API documentation

### Frontend
- **React**: UI framework
- **Axios**: HTTP client
- **React Router**: Navigation

### Infrastructure
- **Docker & Docker Compose**: Containerization
- **Traefik**: API Gateway and reverse proxy
- **Nginx**: Frontend web server
- **PostgreSQL**: Database servers

## 🚀 Getting Started

### Quick Start with Docker

1. **Clone the repository**:
   ```bash
   git clone <repository-url>
   cd ds2025_spring_example
   ```

2. **Start all services**:
   ```bash
   docker-compose up -d --build
   ```

3. **Access the application**:
   - **Frontend**: http://localhost
   - **Traefik Dashboard**: http://localhost:8080
   - **Swagger UI**:
     - Auth Service: http://localhost:8083/swagger-ui.html
     - User Service: http://localhost:8082/swagger-ui.html
     - Device Service: http://localhost:8081/swagger-ui.html

4. **Check service status**:
   ```bash
   docker-compose ps
   docker-compose logs -f <service-name>
   ```

### Local Development (Without Docker)

#### Backend Services

1. **Start PostgreSQL databases** (or use Docker for databases only):
   ```bash
   # Auth DB on port 5434
   # Users DB on port 5432
   # Devices DB on port 5433
   ```

2. **Run Auth Service**:
   ```bash
   cd auth
   ./mvnw spring-boot:run
   # Runs on http://localhost:8083
   ```

3. **Run User Service**:
   ```bash
   cd user
   ./mvnw spring-boot:run
   # Runs on http://localhost:8082
   ```

4. **Run Device Service**:
   ```bash
   cd device
   ./mvnw spring-boot:run
   # Runs on http://localhost:8081
   ```

#### Frontend

1. **Install dependencies**:
   ```bash
   cd frontend-react
   npm install
   ```

2. **Start development server**:
   ```bash
   npm start
   # Runs on http://localhost:3000
   ```

## 📡 API Endpoints

All endpoints are accessed through the API Gateway at `http://localhost` (port 80).

### Authentication

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/auth/register` | Register a new user |
| POST | `/api/auth/auth/login` | Login and get JWT token |

### Admin Operations

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/admin/admin/users` | Get all users (Admin only) |
| POST | `/api/admin/admin/users` | Create new user (Admin only) |
| DELETE | `/api/admin/admin/delete-user/{userId}` | Delete user (Admin only) |

### Device Management

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/devices/devices` | Get all devices |
| POST | `/api/devices/devices` | Create new device |
| GET | `/api/devices/devices/{deviceId}` | Get device by ID |
| PUT | `/api/devices/devices/{deviceId}` | Update device |
| DELETE | `/api/devices/devices/{deviceId}` | Delete device |

### User/Person Management

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/users/people` | Get all people |
| POST | `/api/users/people` | Create new person |
| GET | `/api/users/people/{personId}` | Get person by ID |
| PUT | `/api/users/people/{personId}` | Update person |
| DELETE | `/api/users/people/{personId}` | Delete person |

### User-Device Associations

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/user-devices/user-device/{userId}` | Get all devices for a user |
| POST | `/api/user-devices/user-device/{userId}/{deviceId}` | Associate device to user |
| DELETE | `/api/user-devices/user-device/{userId}/{deviceId}` | Remove device from user |

### Example Requests

**Register User**:
```bash
curl -X POST http://localhost/api/auth/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "user123",
    "password": "password123",
    "role": "CLIENT"
  }'
```

**Login**:
```bash
curl -X POST http://localhost/api/auth/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "user123",
    "password": "password123"
  }'
```

**Get Devices (with JWT)**:
```bash
curl -X GET http://localhost/api/devices/devices \
  -H "Authorization: Bearer <your-jwt-token>"
```

## 📚 Swagger Documentation

Each microservice has its own Swagger UI for interactive API documentation:

- **Auth Service**: http://localhost:8083/swagger-ui.html
- **User Service**: http://localhost:8082/swagger-ui.html
- **Device Service**: http://localhost:8081/swagger-ui.html

Swagger documentation includes:
- All endpoints with HTTP methods
- Request/response schemas
- Authentication requirements
- Example requests

## 🐳 Docker Deployment

### Services and Ports

| Service | External Port | Internal Port | Description |
|---------|--------------|---------------|-------------|
| Traefik | 80, 8080 | - | API Gateway |
| Nginx | 80 (via Traefik) | 80 | Frontend server |
| Auth Service | 8083 | 8080 | Authentication |
| User Service | 8082 | 8080 | User management |
| Device Service | 8081 | 8080 | Device management |
| Auth DB | 5434 | 5432 | Auth database |
| Users DB | 5432 | 5432 | Users database |
| Devices DB | 5433 | 5432 | Devices database |

### Docker Commands

```bash
# Start all services
docker-compose up -d

# Rebuild and start
docker-compose up -d --build

# View logs
docker-compose logs -f <service-name>

# Stop all services
docker-compose down

# Stop and remove volumes (⚠️ deletes data)
docker-compose down -v

# Restart a specific service
docker-compose restart <service-name>
```

## ⚙️ Configuration

### Environment Variables

Each service can be configured via environment variables in `docker-compose.yml`:

**Auth Service**:
- `DB_IP`, `DB_PORT`, `DB_DBNAME`, `DB_USER`, `DB_PASSWORD`
- `USER_SERVICE_URL`: http://user-service:8080
- `DEVICE_SERVICE_URL`: http://device-service:8080

**User/Device Services**:
- `DB_IP`, `DB_PORT`, `DB_DBNAME`, `DB_USER`, `DB_PASSWORD`

### Application Properties

Each service has its own `application.properties` file:
- `auth/src/main/resources/application.properties`
- `user/src/main/resources/application.properties`
- `device/src/main/resources/application.properties`

### Traefik Configuration

- **Static config**: `traefik.yml`
- **Dynamic routing**: `dynamic/path.yml`

## 🧪 Testing

### Manual Testing

1. **Register a user** via `/api/auth/auth/register`
2. **Login** to get JWT token via `/api/auth/auth/login`
3. **Use JWT token** in `Authorization: Bearer <token>` header for protected endpoints
4. **Test CRUD operations** on users, devices, and associations

### Frontend Testing

1. Access http://localhost
2. Register/Login as Admin or Client
3. Use the dashboards to perform CRUD operations
4. Test user-device associations

## 🔒 Security

- **JWT Authentication**: All protected endpoints require valid JWT token
- **Role-Based Access Control**: Admin and Client roles
- **Password Encryption**: BCrypt password hashing
- **Spring Security**: Configured in each microservice
- **CORS**: Configured for frontend communication

## 📊 Inter-Service Communication

- Mesagerie RabbitMQ (nu HTTP între microservicii):
  - Exchange fanout `synchronization.fanout` (durable)
    - `user.sync.queue` – consumă evenimente USER_* în user-service (replică profiluri)
    - `device.sync.queue` – consumă USER_* în device-service (useri pentru asignări/FK), ignoră DEVICE_* (e sursa)
    - `monitoring.sync.queue` – consumă DEVICE_* în monitoring-service (device + maxConsumption)
  - Cozi de comandă (RPC) punct-la-punct:
    - `user.command.queue` – comenzi către user-service (cu răspuns)
    - `device.command.queue` – comenzi către device-service (cu răspuns)
  - Coada de măsurători:
    - `device.measurements.queue` – simulator → monitoring (10 minute simulate; interval real configurabil)

- Simulator (host):
  - `python simulator/device_simulator.py --device-id <uuid> --start 2025-01-01T00:00:00 --interval 2`
  - Trimite JSON `{timestamp, deviceId, measurementValue}` către `device.measurements.queue`.

- WebSocket (monitoring-service):
  - Endpoint: `ws://localhost:8084/ws`
  - Topic-uri: `/topic/device/{deviceId}`, `/topic/device/{deviceId}/alert`

- Frontend:
  - Consumă WS pentru grafice live/alerte; HTTP doar prin gateway/Traefik către API publice.

## 🐛 Troubleshooting

### Services won't start
```bash
# Check logs
docker-compose logs <service-name>

# Check if ports are available
netstat -an | grep <port>

# Rebuild containers
docker-compose build --no-cache <service-name>
```

### Database connection issues
- Verify database containers are running: `docker-compose ps`
- Check database credentials in `docker-compose.yml`
- Ensure services wait for databases: `depends_on` is configured

### API Gateway routing issues
- Check Traefik logs: `docker-compose logs traefik`
- Verify routing rules in `dynamic/path.yml`
- Access Traefik dashboard: http://localhost:8080

## 📝 Notes

- **Database persistence**: Data is stored in Docker volumes
- **Development mode**: Hibernate auto-creates/updates tables
- **Production**: Consider using `validate` or `none` for `ddl-auto`
- **JWT expiration**: Tokens expire after a set time (check `application.properties`)

## 👥 Authors

Project developed for Distributed Systems course.

## 📄 License

This project is for educational purposes.

---

For detailed architecture information, see [ARCHITECTURE.md](./ARCHITECTURE.md).
"# nume" 
"# nume" 
