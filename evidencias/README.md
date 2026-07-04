# Carpeta de Evidencias

Esta carpeta debe contener las **5 capturas de pantalla** requeridas que demuestran:
1. El endpoint público respondiendo **sin token**
2. El endpoint privado rechazando requests **sin token** (401)
3. El endpoint privado respondiendo **con token válido**
4. La obtención del **token desde Cognito**
5. El **reporte de cobertura** de tests

---

## Captura 1: GET /api/events (Público, SIN token) → 200 OK

**Objetivo:** Demostrar que el endpoint público funciona sin autenticación.

**Instrucciones:**
1. Abre Postman
2. Crea una request: `GET http://localhost:8080/api/events`
3. NO agregues header `Authorization`
4. Presiona "Send"
5. Debes ver **Status: 200 OK** y una lista (vacía al inicio)
6. Captura de pantalla: `1_get_events_public_200.png`

**Respuesta esperada:**
```json
[]
```

---

## Captura 2: POST /api/reservations (Privado, SIN token) → 401 Unauthorized

**Objetivo:** Demostrar que los endpoints privados rechazan requests sin token.

**Instrucciones:**
1. Abre Postman
2. Crea una request: `POST http://localhost:8080/api/reservations`
3. Body (JSON):
   ```json
   {
     "attendeeId": 1,
     "eventId": 1
   }
   ```
4. NO agregues header `Authorization`
5. Presiona "Send"
6. Debes ver **Status: 401 Unauthorized**
7. Captura de pantalla: `2_post_reservations_no_token_401.png`

**Respuesta esperada:**
```json
{
  "error": "unauthorized",
  "error_description": "..."
}
```

---

## Captura 3: POST /api/reservations (Privado, CON token) → 201 Created

**Objetivo:** Demostrar que los endpoints privados funcionan con token válido de Cognito.

**Instrucciones:**
1. Primero, obtén un token (ver Captura 4)
2. Crea test data ejecutando (en orden):
   - `POST /api/events` para crear evento (requiere token)
   - `POST /api/attendees` para crear asistente (requiere token)
3. Luego crea la reserva:
   - Request: `POST http://localhost:8080/api/reservations`
   - Header: `Authorization: Bearer <TU_ACCESS_TOKEN>`
   - Body:
     ```json
     {
       "attendeeId": 1,
       "eventId": 1
     }
     ```
4. Presiona "Send"
5. Debes ver **Status: 201 Created** con los detalles de la reserva
6. Captura de pantalla: `3_post_reservations_with_token_201.png`

**Respuesta esperada:**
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

---

## Captura 4: Obtención del Token desde Cognito (Hosted UI + Token Response)

**Objetivo:** Demostrar el flujo completo de autenticación con el User Pool de prueba.

### Parte A: Hosted UI (Sign Up / Login)

**Instrucciones:**
1. Abre en el navegador:
   ```
   https://us-east-1yzwnali2a.auth.us-east-1.amazoncognito.com/login?client_id=3gv2oqe4niko3s47srn1kitsk6&response_type=code&scope=email+openid+phone&redirect_uri=https%3A%2F%2Fd84l1y8p4kdic.cloudfront.net
   ```
2. Haz clic en "Sign up"
3. Crea un usuario (email, password, etc.)
4. Confirma tu email (si es necesario)
5. Inicia sesión
6. Captura de pantalla: `4a_cognito_hosted_ui_login.png`

### Parte B: Token Response

**Instrucciones:**
1. Tras el login en Hosted UI, serás redireccionado a:
   ```
   https://d84l1y8p4kdic.cloudfront.net/?code=XXXXX
   ```
2. Copia el `code` de la URL
3. En Postman, ve a la request "1.1 Obtener Access Token"
4. Reemplaza el valor de `code` en el body
5. Presiona "Send"
6. Debes ver **Status: 200 OK** con el `access_token`
7. Captura de pantalla: `4b_cognito_token_response.png`

**Respuesta esperada:**
```json
{
  "access_token": "eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9...",
  "token_type": "Bearer",
  "expires_in": 3600,
  "refresh_token": "eyJjdHkiOiJKV1QiLCJlbmMiOiJBMjU2R0NNIiwiYWxnIjoiUlNBLU9BRVAifQ...",
  "id_token": "eyJraWQiOiJBQkNERUZHSElKS0xNTk9QUVJTVFVWV1hZWiIsImFsZyI6IlJTMjU2In0..."
}
```

---

## Captura 5: Reporte de Cobertura (100% en Services)

**Objetivo:** Demostrar que la capa de servicios tiene 100% de cobertura de líneas y ramas.

**Instrucciones:**
1. Ejecuta en terminal:
   ```bash
   cd "C:\Users\Lenovo\Desktop\tarea 07"
   mvn clean test jacoco:report
   ```
2. Abre en navegador: `target/site/jacoco/index.html`
3. Navega a: `com.pucetec.events.services`
4. Verifica que cada servicio muestre:
   - **EventService**: Line Coverage = 100%, Branch Coverage = 100%
   - **AttendeeService**: Line Coverage = 100%, Branch Coverage = 100%
   - **ReservationService**: Line Coverage = 100%, Branch Coverage = 100%
5. Captura de pantalla: `5_jacoco_coverage_report_100_percent.png`

Ejemplo de lo que debes ver:
```
Missed Instructions: 0
Complexity Missed: 0
Line Coverage: 100%
Branch Coverage: 100%
```

---

## Resumenen de Archivos de Captura

| # | Nombre del archivo | Descripción |
|---|---|---|
| 1 | `1_get_events_public_200.png` | GET /api/events SIN token → 200 OK |
| 2 | `2_post_reservations_no_token_401.png` | POST /api/reservations SIN token → 401 Unauthorized |
| 3 | `3_post_reservations_with_token_201.png` | POST /api/reservations CON token → 201 Created |
| 4a | `4a_cognito_hosted_ui_login.png` | Cognito Hosted UI con Sign Up / Login |
| 4b | `4b_cognito_token_response.png` | Response de /oauth2/token con access_token |
| 5 | `5_jacoco_coverage_report_100_percent.png` | Reporte de cobertura JaCoCo (100% en services) |

---

## Instrucciones Generales para Capturar Pantallas

### Usar Postman
- En la sección superior derecha, presiona "Print" o usa Print Screen
- O usa las herramientas de captura de Windows (Win + Shift + S)

### Usar Navegador (Cognito Hosted UI)
- Windows: Print Screen o Win + Shift + S
- Mac: Cmd + Shift + 4
- Linux: PrintScreen

### Usar Firefox/Chrome DevTools
- Presiona F12 → Herramientas de captura → Capturar pantalla

### Guardar en Formato
- Preferiblemente: PNG o JPEG
- Tamaño: 1920x1080 o similar (estándar de pantalla)

---

## Checklist Antes de Entregar

- [ ] 1_get_events_public_200.png - Status 200, sin Authorization header
- [ ] 2_post_reservations_no_token_401.png - Status 401, POST sin token
- [ ] 3_post_reservations_with_token_201.png - Status 201, POST con Bearer token
- [ ] 4a_cognito_hosted_ui_login.png - Página de login de Cognito con Sign Up visible
- [ ] 4b_cognito_token_response.png - JSON response con access_token
- [ ] 5_jacoco_coverage_report_100_percent.png - JaCoCo mostrando 100% Line y Branch Coverage

---

## Notas Importantes

1. **Las capturas deben ser claras:** Se debe ver el URL, el método HTTP, los headers, y el response.
2. **Orden de ejecución:** Primero crea el evento y asistente, luego crea la reserva.
3. **Token válido:** El token de Cognito expira después de 1 hora. Si es necesario, obtén uno nuevo.
4. **Cognito es compartido:** El User Pool es de prueba y es compartido. Otros pueden crear usuarios también.
5. **Base de datos en memoria:** Cada vez que reinicies la aplicación, los datos se pierden.
