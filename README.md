# DevConnect - Spring Boot Class Project

A Spring Boot REST API application for DevConnect, featuring developer profile management and service health monitoring.

---

## 🛠️ Tech Stack & Prerequisites

- **Java**: 17+ (OpenJDK / Eclipse Temurin 17)
- **Framework**: Spring Boot 4.1.2
- **Build Tool**: Apache Maven (Maven Wrapper `./mvnw` included)

---

## 🚀 Getting Started

### 1. Prerequisites Check
Ensure Java 17+ is installed and configured:
```bash
java -version
```

### 2. Build the Project
Compile the code and verify dependencies:
```bash
./mvnw clean compile
```

### 3. Run Tests
Execute the unit and context tests:
```bash
./mvnw test
```

### 4. Run the Application
Start the Spring Boot application locally:
```bash
./mvnw spring-boot:run
```
By default, the server will start on port `8080`.

---

## 📡 API Endpoints

### Health & Status
| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/health` | Returns backend health message |
| `GET` | `/api/v1/status` | Returns service status and timestamp |

### Developer Profiles
| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/v1/developers/{id}` | Fetch developer details by ID |
| `GET` | `/api/v1/developers/{skill1}/{skill2}` | Filter developers by skills |
| `GET` | `/api/v1/developers/search?skill=Java&city=Bangalore&count=10` | Search developers by skill, city, and count |
| `POST` | `/api/v1/developers` | Create a new developer profile |
