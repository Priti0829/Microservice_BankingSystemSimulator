# Banking Microservices Simulator 

This package contains a fuller implementation of the Banking Microservices starter with:
- Atomic account balance updates in Account service
- DTOs, validations, global exception handling
- Transaction service with Feign clients + Resilience4j circuit breakers + fallback
- Notification service with DTO
- API Gateway + Eureka
- Dockerfiles and docker-compose

## How to build & run

1. Install Java 17, Maven, Docker, Docker Compose.
2. From the project root build modules:
   ```
   mvn -T 1C clean package -DskipTests
   ```
3. Run with docker:
   ```
   docker compose up --build
   ```
4. Test with Postman:
