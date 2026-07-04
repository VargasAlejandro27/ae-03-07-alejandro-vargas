# Microservicio Events - Plataforma de Reserva de Entradas

Microservicio backend para una plataforma de reserva de entradas para eventos (conciertos, festivales, charlas) con autenticación AWS Cognito, arquitectura por capas y 100% de cobertura de tests en la capa de servicios.

## Características

- ✅ **Arquitectura por capas**: Controllers → Services → Repositories → Entities
- ✅ **Seguridad con AWS Cognito**: OAuth2 Resource Server con validación de JWT
- ✅ **Endpoints públicos y privados**: `GET /api/events/**` sin token, resto requiere autenticación
- ✅ **Validaciones de negocio completas**: 8 excepciones personalizadas con manejo global
- ✅ **Base de datos H2**: En memoria para desarrollo
- ✅ **100% de cobertura de tests**: Capa `services` con Mockito y JUnit 5
- ✅ **DTOs y Mappers**: Separación entre Entity y Response
- ✅ **Transacciones**: Control automático de disponibilidad de tickets

## Estructura del Proyecto

```
src/main/kotlin/com/pucetec/events/
├── EventsApplication.kt
├── config/
│   └── SecurityConfig.kt
├── controllers/
│   ├── EventController.kt
│   ├── AttendeeController.kt
│   └── ReservationController.kt
├── dto/
│   ├── EventDto.kt
│   ├── AttendeeDto.kt
│   └── ReservationDto.kt
├── entities/
│   ├── Event.kt
│   ├── Attendee.kt
│   └── Reservation.kt
├── exceptions/
│   ├── DomainExceptions.kt
│   ├── ExceptionResponse.kt
│   └── GlobalExceptionHandler.kt
├── mappers/
│   ├── EventMapper.kt
│   ├── AttendeeMapper.kt
│   └── ReservationMapper.kt
├── repositories/
│   ├── EventRepository.kt
│   ├── AttendeeRepository.kt
│   └── ReservationRepository.kt
└── services/
    ├── EventService.kt
    ├── AttendeeService.kt
    └── ReservationService.kt

src/test/kotlin/com/pucetec/events/services/
├── EventServiceTest.kt
├── AttendeeServiceTest.kt
└── ReservationServiceTest.kt
```

## Requisitos

- **Java**: 17 o superior
- **Maven**: 3.9.x
- **Spring Boot**: 3.2.0

## Instalación y Compilación

### 1. Entrar a la carpeta del proyecto

```powershell
cd "C:\Users\Lenovo\Desktop\tarea 07"
```

### 2. Compilar el proyecto

```powershell
& "C:\apache-maven\bin\mvn.cmd" clean compile -DskipTests
```

### 3. Ejecutar los tests con cobertura

```powershell
& "C:\apache-maven\bin\mvn.cmd" test
```

Ver el reporte de cobertura en `target/site/jacoco/index.html`

### 4. Ejecutar la aplicación

Opción 1: usar el puerto 8080

```powershell
& "C:\apache-maven\bin\mvn.cmd" spring-boot:run
```

Opción 2: si el puerto 8080 está ocupado, usar el puerto 8081

```powershell
$env:SPRING_APPLICATION_JSON='{"server":{"port":8081}}'
& "C:\apache-maven\bin\mvn.cmd" spring-boot:run
```

La aplicación quedará disponible en:
- `http://localhost:8080` (si usas la opción 1)
- `http://localhost:8081` (si usas la opción 2)

### 5. Verificar que la API responde

```powershell
curl.exe -i http://localhost:8081/api/events
```

Respuesta esperada:
```json
[]
```

## Tablas y Relaciones (Entities)

### `attendees`
| Columna | Tipo | Restricción |
|---------|------|-------------|
| `id` | BIGINT | PRIMARY KEY, AUTO_INCREMENT |
| `name` | VARCHAR | NOT NULL |
| `email` | VARCHAR | NOT NULL |

### `events`
| Columna | Tipo | Restricción |
|---------|------|-------------|
| `id` | BIGINT | PRIMARY KEY, AUTO_INCREMENT |
| `name` | VARCHAR | NOT NULL |
| `venue` | VARCHAR | NOT NULL |
| `totalTickets` | INT | NOT NULL |
| `availableTickets` | INT | NOT NULL |

### `reservations`
| Columna | Tipo | Restricción |
|---------|------|-------------|
| `id` | BIGINT | PRIMARY KEY, AUTO_INCREMENT |
| `attendee_id` | BIGINT | FOREIGN KEY → `attendees(id)` |
| `event_id` | BIGINT | FOREIGN KEY → `events(id)` |
| `status` | VARCHAR | NOT NULL (ACTIVE \| CANCELLED) |
| `createdAt` | TIMESTAMP | NOT NULL |

## Endpoints

### Públicos (sin token)

#### `GET /api/events` - Listar todos los eventos
```bash
curl http://localhost:8080/api/events
```

**Respuesta 200:**
```json
[
  {
    "id": 1,
    "name": "Rock Concert",
    "venue": "Madison Square Garden",
    "totalTickets": 1000,
    "availableTickets": 995
  }
]
```

#### `GET /api/events/{id}` - Obtener evento por ID
```bash
curl http://localhost:8080/api/events/1
```

---

### Privados (requieren token de Cognito)

#### `POST /api/events` - Crear un evento
```bash
curl -X POST http://localhost:8080/api/events \
  -H "Authorization: Bearer <ACCESS_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Jazz Festival",
    "venue": "Lincoln Center",
    "totalTickets": 500
  }'
```

**Respuesta 201:**
```json
{
  "id": 2,
  "name": "Jazz Festival",
  "venue": "Lincoln Center",
  "totalTickets": 500,
  "availableTickets": 500
}
```

#### `POST /api/attendees` - Crear un asistente
```bash
curl -X POST http://localhost:8080/api/attendees \
  -H "Authorization: Bearer <ACCESS_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "email": "john@example.com"
  }'
```

**Respuesta 201:**
```json
{
  "id": 1,
  "name": "John Doe",
  "email": "john@example.com"
}
```

#### `POST /api/reservations` - Reservar una entrada
```bash
curl -X POST http://localhost:8080/api/reservations \
  -H "Authorization: Bearer <ACCESS_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{
    "attendeeId": 1,
    "eventId": 1
  }'
```

**Respuesta 201:**
```json
{
  "id": 1,
  "attendeeId": 1,
  "attendeeName": "John Doe",
  "eventId": 1,
  "eventName": "Rock Concert",
  "status": "ACTIVE",
  "createdAt": "2026-07-03T10:30:00"
}
```

#### `GET /api/reservations` - Listar todas las reservas
```bash
curl http://localhost:8080/api/reservations \
  -H "Authorization: Bearer <ACCESS_TOKEN>"
```

#### `PUT /api/reservations/{id}/cancel` - Cancelar una reserva
```bash
curl -X PUT http://localhost:8080/api/reservations/1/cancel \
  -H "Authorization: Bearer <ACCESS_TOKEN>"
```

**Respuesta 200:**
```json
{
  "id": 1,
  "attendeeId": 1,
  "attendeeName": "John Doe",
  "eventId": 1,
  "eventName": "Rock Concert",
  "status": "CANCELLED",
  "createdAt": "2026-07-03T10:30:00"
}
```

---

## Excepciones y Códigos HTTP

| Excepción | HTTP | Descripción |
|-----------|------|-------------|
| `BlankFieldException` | 400 | Campo en blanco (name, venue, email) |
| `InvalidCapacityException` | 400 | `totalTickets < 1` |
| `AttendeeNotFoundException` | 404 | Asistente no existe |
| `EventNotFoundException` | 404 | Evento no existe |
| `ReservationNotFoundException` | 404 | Reserva no existe |
| `SoldOutException` | 409 | Evento agotado (`availableTickets ≤ 0`) |
| `ReservationLimitExceededException` | 409 | Asistente con 4+ reservas ACTIVE |
| `ReservationAlreadyCancelledException` | 409 | Reserva ya cancelada |

---

## Autenticación con AWS Cognito

### Pool de Prueba

| Dato | Valor |
|------|-------|
| **Región** | `us-east-1` |
| **User Pool ID** | `us-east-1_yzwNALI2A` |
| **issuer-uri** (en `application.yml`) | `https://cognito-idp.us-east-1.amazonaws.com/us-east-1_yzwNALI2A` |
| **Hosted UI** | `https://us-east-1yzwnali2a.auth.us-east-1.amazoncognito.com` |
| **Client ID** | `3gv2oqe4niko3s47srn1kitsk6` |
| **Client Secret** | `14qdd388f1j6fge52el3l5r2ouvcg5sperlno3701t2jj1chgeiu` |
| **Redirect URI** | `https://d84l1y8p4kdic.cloudfront.net` |

### Obtener un Token de Acceso

#### 1. Autorregistrarse en Hosted UI

Abre en el navegador:
```
https://us-east-1yzwnali2a.auth.us-east-1.amazoncognito.com/login?client_id=3gv2oqe4niko3s47srn1kitsk6&response_type=code&scope=email+openid+phone&redirect_uri=https%3A%2F%2Fd84l1y8p4kdic.cloudfront.net
```

Haz clic en **"Sign up"** y crea tu usuario. Después, inicia sesión.

#### 2. Copiar el `code` de la URL de redirección

Tras el login, se redireccionará a:
```
https://d84l1y8p4kdic.cloudfront.net/?code=XXXX...
```

Copia el valor de `code`.

#### 3. Intercambiar el `code` por tokens

Ejecuta en Postman o terminal:

```bash
curl --location 'https://us-east-1yzwnali2a.auth.us-east-1.amazoncognito.com/oauth2/token' \
  --header 'Content-Type: application/x-www-form-urlencoded' \
  --data-urlencode 'grant_type=authorization_code' \
  --data-urlencode 'client_id=3gv2oqe4niko3s47srn1kitsk6' \
  --data-urlencode 'client_secret=14qdd388f1j6fge52el3l5r2ouvcg5sperlno3701t2jj1chgeiu' \
  --data-urlencode 'code=<PEGA_TU_CODE>' \
  --data-urlencode 'redirect_uri=https://d84l1y8p4kdic.cloudfront.net'
```

**Respuesta:**
```json
{
  "access_token": "eyJhbGc...",
  "token_type": "Bearer",
  "expires_in": 3600,
  "refresh_token": "...",
  "id_token": "..."
}
```

Usa el `access_token` en el header `Authorization: Bearer <access_token>` de los endpoints privados.

---

## Tests y Cobertura

### Ejecutar todos los tests

```bash
mvn test
```

### Generar reporte de cobertura

```bash
mvn test jacoco:report
```

Abre `target/site/jacoco/index.html` para ver la cobertura en:
- **EventService**: 100% líneas, 100% ramas
- **AttendeeService**: 100% líneas, 100% ramas
- **ReservationService**: 100% líneas, 100% ramas

### Ejemplo de test en IntelliJ IDEA

Haz clic derecho en una clase de test (`EventServiceTest.kt`) → **"Run with Coverage"** → Ver resultado en la pestaña "Coverage".

---

## Configuración (application.yml)

```yaml
spring:
  application:
    name: events
  datasource:
    url: jdbc:h2:mem:testdb
    driverClassName: org.h2.Driver
    username: sa
    password:
  jpa:
    database-platform: org.hibernate.dialect.H2Dialect
    hibernate:
      ddl-auto: create-drop
    show-sql: false
  h2:
    console:
      enabled: true
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: https://cognito-idp.us-east-1.amazonaws.com/us-east-1_yzwNALI2A

server:
  port: 8080
```

---

## Validaciones de Negocio (100% Cobertura)

### EventService

- ✅ `createEvent`: name blank → `BlankFieldException`
- ✅ `createEvent`: venue blank → `BlankFieldException`
- ✅ `createEvent`: totalTickets < 1 → `InvalidCapacityException`
- ✅ `createEvent`: camino feliz
- ✅ `getAllEvents`: retorna lista
- ✅ `getEventById`: evento existe
- ✅ `getEventById`: evento no existe

### AttendeeService

- ✅ `createAttendee`: name blank → `BlankFieldException`
- ✅ `createAttendee`: email blank → `BlankFieldException`
- ✅ `createAttendee`: camino feliz
- ✅ `getAttendeeById`: asistente existe
- ✅ `getAttendeeById`: asistente no existe

### ReservationService

- ✅ `createReservation`: asistente no existe → `AttendeeNotFoundException`
- ✅ `createReservation`: evento no existe → `EventNotFoundException`
- ✅ `createReservation`: evento agotado → `SoldOutException`
- ✅ `createReservation`: límite de 4 reservas → `ReservationLimitExceededException`
- ✅ `createReservation`: camino feliz (decrementa `availableTickets`)
- ✅ `cancelReservation`: reserva no existe → `ReservationNotFoundException`
- ✅ `cancelReservation`: ya cancelada → `ReservationAlreadyCancelledException`
- ✅ `cancelReservation`: camino feliz (incrementa `availableTickets`)
- ✅ `getAllReservations`: retorna lista
- ✅ `getReservationById`: existe y no existe

---

## Colección de Postman

Importa el archivo `events-api.postman_collection.json` en Postman. Contiene:
- Requests públicos (sin autenticación)
- Requests privados (con variable `{{ACCESS_TOKEN}}`)

---

## Próximos Pasos

1. **Compilar y ejecutar**: `mvn spring-boot:run`
2. **Obtener token**: Seguir los pasos de "Autenticación con AWS Cognito"
3. **Probar endpoints**: Usar Postman o curl
4. **Ejecutar tests**: `mvn test`
5. **Ver cobertura**: Abrir `target/site/jacoco/index.html`

---

## Licencia

Este proyecto es parte de la asignatura de Arquitectura de Software (PUCE 2026).
#   a e - 0 3 - 0 7 - a l e j a n d r o - v a r g a s  
 