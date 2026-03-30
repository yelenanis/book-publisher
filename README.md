# Book Publishing Platform

A scalable backend platform built in Java Spring Boot where users can register, login, and publish their own books.
- ---

## ✨ Key Features
- **User authentication & authorization** using Spring Security and JWT tokens
- **REST APIs** for creating, reading, updating, and deleting books
- **PostgreSQL database** via Hibernate
- **Dockerized environment** for easy deployment (Dockerfile + docker-compose)
- **Security best practices** implemented for authentication and data protection
- **Scalable architecture**: separation of controller, service, and repository layers
- ---

## 🛠 Tech Stack
- **Backend:** Java, Spring Boot, Spring Security, JWT, Hibernate
- **Database:** PostgreSQL (Production/Local), H2 (Testing)
- **Containerization:** Docker
- **Testing:** Unit & integration tests (JUnit, Mockito, MockMvc)
- ---

## Architecture Notes
- Stateless authentication with JWT for secure and scalable API
- Modular design for maintainability and extensibility
- Docker Compose configured for local development and testing
- ---

## ⚙️ Setup & Configuration

### 1. Prerequisites
   - Java 17 or higher
   - Maven
   - Docker & Docker Compose <br>
     **Note for WSL users:** If you get a "permission denied" error when running docker commands,
                             run 
```bash 
   sudo usermod -aG docker $USER 
   ``` 
   and restart your terminal. 

### 2. Environment variables <br>
   The application uses environment variables for sensitive data. <br>
   Create a **.env** file in the root directory of the project and populate it with the following:
   ```bash
   DB_HOST=localhost
   DB_PORT=5432
   DB_NAME=book-publisher
   DB_USERNAME=your_postgres_user
   DB_PASSWORD=your_postgres_password
   JWT_SECRET=your_very_long_and_secure_random_string_at_least_32_chars
   ```
   The application is configured to automatically pull values from this file via `application-local.properties`. <br>
   **Note**: For security reasons, the .env file is excluded from version control (git). <br>
   There is an .env.example file to help you create your .env file.
---

### 3. Running the application

### * Option A: Running with Docker (Recommended)

   You don't need Maven or Java installed locally to run the platform in this mode.
   ```bash
   docker-compose up --build
   ```
   **Note:** The system will use a Multi-stage Docker build to compile the code and will wait for the database to be "Healthy" before starting the app. <br>
   
### * Option B: Running for Development (Hybrid: Docker + Maven)
   Best for rapid development. Run the DB in Docker and the app in your IDE.
   - Start the database:
   ```bash
   docker-compose up -d db
   ```
   - Run the app (ensure DB_HOST=localhost in your local settings):
   ```bash
   mvn spring-boot:run -Dspring-boot.run.profiles=local
   ```
---
## Testing
   The project uses an H2 In-Memory Database for integration tests to ensure speed and zero-dependency on external services.
   - **Isolation:** Each test class cleans the database (cascade delete) to prevent data leakage.
   - **Execution:**
     ```bash
      mvn test
      ```
---

3. Access API endpoints at http://localhost:8080
   - Auth Endpoints: /auth/login
   - User Endpoints: /users/**
   - Books Endpoints: /books/**
