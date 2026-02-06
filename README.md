# Maven Multi-Module Spring Boot Monolith with OAuth2

A production-ready Spring Boot 3.5.6 monolithic application with:
- OAuth2 Authorization Server (Auth Server)
- React + Vite Frontend packaged as WebJars
- Spring Boot Resource Server Backend with JPA/Hibernate
- MapStruct DTOs for API responses
- Lombok for reduced boilerplate
- H2 in-memory database for testing
- PostgreSQL support for Supabase production

## Project Structure

```
monolith-parent/
├── auth-server/              # OAuth2 Authorization Server (Port 9000)
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/example/auth/
│       │   ├── AuthServerApplication.java
│       │   └── config/
│       │       ├── AuthorizationServerConfig.java
│       │       └── SecurityConfig.java
│       └── resources/
│           └── application.yaml
├── frontend/                 # React + Vite (WebJars)
│   ├── pom.xml
│   ├── package.json
│   └── src/
│       ├── components/       # React Bootstrap components
│       ├── pages/            # Route pages
│       ├── context/          # Auth context for OAuth2 PKCE
│       ├── services/         # API client with JWT auth
│       └── types/            # TypeScript types for DTOs
├── backend/                  # Spring Boot API Server (Port 8080)
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/example/backend/
│       │   ├── BackendApplication.java
│       │   ├── config/       # Security & CORS config
│       │   ├── controller/   # REST controllers (return DTOs)
│       │   ├── dto/          # Data Transfer Objects
│       │   ├── entity/       # JPA entities
│       │   ├── mapper/       # MapStruct mappers
│       │   ├── repository/   # JPA repositories
│       │   └── service/      # Business logic (uses entities)
│       ├── test/
│       │   ├── java/com/example/backend/
│       │   │   └── DevelopmentApplication.java
│       │   └── resources/
│       │       └── application-test.yaml
│       └── resources/
│           ├── application.yaml
│           ├── application-dev.yaml
│           └── application-test.yaml
└── pom.xml                   # Root aggregator POM
```

## Quick Start

### Prerequisites
- Java 21+
- Maven 3.8+
- Node.js 20+ (for frontend development)
- PostgreSQL (for production)

### Development Environment Setup

#### 1. Start Auth Server (Port 9000)
```bash
cd auth-server
mvn spring-boot:run
```

Test user credentials:
- Username: `user`
- Password: `password`

#### 2. Start Backend (Port 8080)
```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.arguments=--spring.profiles.active=dev
```

Uses H2 in-memory database in dev profile.
Access H2 Console: http://localhost:8080/h2-console

#### 3. Start Frontend (Port 5173)
```bash
cd frontend
npm install
npm run dev
```

Frontend uses Vite dev server with proxy configuration:
- `/api/*` → http://localhost:8080
- `/oauth2/*` → http://localhost:9000

#### 4. Test OAuth2 Flow
1. Navigate to http://localhost:5173
2. Click "Login with OAuth2"
3. Redirect to http://localhost:9000 (Auth Server)
4. Login with `user` / `password`
5. Authorize the frontend-client
6. Redirect to http://localhost:5173/callback
7. JWT token stored in-memory, API calls now authenticated

### Production Build

Build all modules into a single executable JAR:

```bash
mvn clean install
```

Run the backend JAR (includes frontend as WebJars):
```bash
cd backend
java -jar target/backend-1.0.0.jar
```

The application serves:
- Frontend UI: http://localhost:8080 (from WebJars)
- Backend API: http://localhost:8080/api/*
- Auth Server must run separately or be containerized

## Architecture Highlights

### Authentication Flow (OAuth2 PKCE)
1. Frontend redirects to Auth Server `/oauth2/authorize` with PKCE challenge
2. User logs in with credentials (user/password)
3. Auth Server redirects back with authorization code
4. Frontend exchanges code for JWT token (public client, no client_secret)
5. Frontend stores JWT in-memory (sessionStorage cleared on refresh)
6. API requests include `Authorization: Bearer {token}`
7. Backend validates JWT signature and issuer

### DTO Pattern
- **Controllers** return `@RestController` with `ItemDto` (Data Transfer Objects)
- **Services** work exclusively with `Item` entity objects
- **Mappers** use MapStruct for type-safe, zero-overhead conversions

### Security Layers
- **Auth Server**: OAuth2 Authorization Server with PKCE support
- **Backend**: OAuth2 Resource Server validates JWT tokens
- **Frontend**: Stores JWT in-memory, cleared on logout
- **CORS**: Configured for localhost development, restrictive in production

### Database Support
- **Development**: H2 in-memory (no setup required)
- **Testing**: H2 in-memory with test profile
- **Production**: PostgreSQL via Supabase

Configure Supabase connection in `application.yaml`:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://your-supabase-host:5432/postgres
    username: postgres
    password: your-password
```

## Configuration Profiles

### `dev` Profile (Development)
- H2 in-memory database (auto-created)
- Hibernate DDL auto: create-drop
- Detailed SQL logging
- CORS: Open to localhost:5173

### `test` Profile (Testing)
- H2 in-memory database
- Hibernate DDL auto: create-drop
- Silent SQL (debugging turned off)

### Production (Default)
- PostgreSQL connection (Supabase)
- Hibernate DDL auto: update
- Restricted CORS
- Optimized logging levels

## Logging

Uses SLF4J with Logback. Configure via `application.yaml`:

```yaml
logging:
  level:
    com.example.backend: DEBUG
    org.springframework.security: INFO
```

All services and controllers use `@Slf4j` annotation from Lombok.

## API Examples

### Create Item
```bash
curl -X POST http://localhost:8080/api/items \
  -H "Authorization: Bearer {jwt_token}" \
  -H "Content-Type: application/json" \
  -d '{"name": "Sample Item", "description": "A test item"}'
```

### Get All Items
```bash
curl http://localhost:8080/api/items \
  -H "Authorization: Bearer {jwt_token}"
```

### Update Item
```bash
curl -X PUT http://localhost:8080/api/items/1 \
  -H "Authorization: Bearer {jwt_token}" \
  -H "Content-Type: application/json" \
  -d '{"name": "Updated Item", "description": "Updated description"}'
```

### Delete Item
```bash
curl -X DELETE http://localhost:8080/api/items/1 \
  -H "Authorization: Bearer {jwt_token}"
```

## Environment Variables

### Production (PostgreSQL)
```bash
export DB_HOST=your-supabase-host
export DB_PORT=5432
export DB_NAME=postgres
export DB_USER=postgres
export DB_PASSWORD=your-password
```

Configure in `application.yaml` or via Spring Boot properties:
```bash
java -jar backend-1.0.0.jar \
  --spring.datasource.url=jdbc:postgresql://$DB_HOST:$DB_PORT/$DB_NAME \
  --spring.datasource.username=$DB_USER \
  --spring.datasource.password=$DB_PASSWORD
```

## Troubleshooting

### Frontend can't reach backend
- Ensure backend is running on port 8080
- Check CORS configuration in `SecurityConfig.java`
- Verify proxy setup in `frontend/vite.config.ts`

### Login redirect loop
- Ensure Auth Server is running on port 9000
- Verify client redirect URI in `AuthorizationServerConfig.java`
- Check browser console for CORS errors

### JWT validation fails
- Verify Auth Server issuer URL: `http://localhost:9000`
- Check JWT expiration time (1 hour default)
- Ensure `Authorization` header format: `Bearer {token}`

### H2 Console Not Accessible
- Access via: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:testdb`
- Username: `sa`
- Password: (leave empty)

## Performance Considerations

- JWT tokens stored in-memory (no database lookups)
- MapStruct mappers compiled to zero-overhead bytecode
- H2 in-memory provides instant test database
- Connection pooling via HikariCP (default)
- Stateless security (no session storage)

## Next Steps

1. **Add more entities**: Create additional JPA entities, DTOs, services, and controllers
2. **Frontend pages**: Add edit/create pages for item management
3. **Error handling**: Enhance `@RestControllerAdvice` with custom exceptions
4. **Testing**: Add integration tests with `@SpringBootTest` and H2
5. **Docker**: Create Dockerfile for containerized deployment
6. **CI/CD**: Set up GitHub Actions for automated builds and tests

## License

This project is provided as-is for educational and development purposes.
