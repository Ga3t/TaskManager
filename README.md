# Task Manager API

REST API for task management with JWT authentication.

## Technologies

- Java 21
- Spring Boot 4
- Spring Security 7
- Spring Data JPA
- PostgreSQL
- JWT (jjwt)
- Maven
- Docker
- JUnit 5 + Mockito

## Run

### Through Docker (recommended)

```bash
docker-compose up --build
```
The app will be available at http://localhost:8080.

## Locally
Start PostgreSQL and create a database:
```SQL
CREATE DATABASE taskmanager;
```
If necessary, update the settings in ```src/main/resources/application.yml```
#### Launch the application:
```bash
mvn spring-boot:run
```
## API Endpoints
### Authentication
|Method|URL|Description|Auth|
|-----|----|--------|----|
|POST	|```/auth/register```|Registration|❌|
|POST	|```/auth/login```|	Login (JWT)|❌|

### Tasks
|Method|URL|Description|Auth|
|-----|----|--------|----|
|GET|```/tasks```|List of tasks|✅|
|GET|```/tasks/{id}```|One task|✅|
|POST|```/tasks```|Create a task|✅|
|PUT|```/tasks/{id}```|Update task|✅|
|DELETE|```/tasks/{id}```|Delete task|✅|

### GET /tasks parameters
- pageNo (int, default: 0) — page number
- pageSize (int, default: 10) — page size
- sortBy (string, default: createdAt)
- sortDir (string, asc / desc, default: desc)
- status (TODO / IN_PROGRESS / DONE)
- priority (LOW / MEDIUM / HIGH)
## Requests examples
### Registration
```bash
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john",
    "email": "john@example.com",
    "password": "password123"
  }'
```
### Login
```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john",
    "password": "password123"
  }'
```
*The response contains a token field that must be passed in the header.:*

```http
Authorization: Bearer <JWT>
```
### Creating a task
```Bash
curl -X POST http://localhost:8080/tasks \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <TOKEN>" \
  -d '{
    "title": "Fix bug",
    "description": "Fix login bug",
    "status": "TODO",
    "priority": "HIGH"
  }'
```
### Receiving tasks with filters
```Bash
# Все задачи
GET /tasks

# Фильтр по статусу
GET /tasks?status=TODO

# Фильтр по приоритету и сортировка
GET /tasks?priority=HIGH&sortBy=createdAt&sortDir=desc

# Пагинация
GET /tasks?pageNo=0&pageSize=5
```
## Architecture
Classic three-layer:

1.Controller — REST enspoints

2.Service — business logic

3.Repository — access to the database

## Packages:
- ```controllers``` — AuthController, TaskController
- ```services``` — AuthService, TaskService, TaskServiceImpl, CustomUserDetailsService, AuthServiceImpl
- ```security``` — JwtService, JwtAuthenticationFilter, SecurityConfig, SecurityUtils, CustomAuthentificationToken
- ```repository``` — UserRepository, TaskRepository
- ```entity``` — UserEntity, TaskEntity, Role, Status, Priority
- ```dto``` — TaskDto, TaskResponseDto, LoginRequest, RegisterRequest, AuthResponse, ErrorResponse
- ```mapper``` — TaskMapper
- ```exception``` — GlobalExceptionHandler + custom exceptions

## Testing
### Unit tests:
- ```TaskServiceImplTest```
- ```AuthServiceTest```
- ```AuthControllerTest```
- ```TaskControllerTest```
### Integration tests:
- ```AuthControllerIntegrationTest```
- ```TaskControllerIntegrationTest```

### Running tests:
```Bash
mvn test
```
## Docker
```Dockerfile``` — application assembly
```docker-compose.yml``` — launch app + PostgreSQL with one command:
```Bash
docker-compose up --build
```
