# Quick Reference - Referencia Rápida

## 🚀 Ejecutar en 5 Minutos

### 1. Compilar
```powershell
cd "C:\Users\Lenovo\Desktop\tarea 07"
mvn clean compile -DskipTests
```

### 2. Ejecutar la aplicación
```powershell
mvn spring-boot:run
```

### 3. Verificar que funciona
```powershell
curl http://localhost:8080/api/events
```

Debes ver: `[]` (array vacío)

---

## 🔑 Obtener Token (Rápido)

1. Abre: https://us-east-1yzwnali2a.auth.us-east-1.amazoncognito.com/login?client_id=3gv2oqe4niko3s47srn1kitsk6&response_type=code&scope=email+openid+phone&redirect_uri=https%3A%2F%2Fd84l1y8p4kdic.cloudfront.net
2. Sign up → Crea usuario
3. Login
4. Copia el `code` de la URL de redirección
5. En Postman, usa la request "1.1 Obtener Access Token"
6. Copia el `access_token` del response

---

## 📋 Endpoints de Prueba

### Públicos (sin token)
```bash
# Listar eventos
curl http://localhost:8080/api/events

# Evento con ID 1
curl http://localhost:8080/api/events/1
```

### Privados (con token)
```bash
# Crear evento
curl -X POST http://localhost:8080/api/events \
  -H "Authorization: Bearer <TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{"name":"Concert","venue":"Arena","totalTickets":100}'

# Crear asistente
curl -X POST http://localhost:8080/api/attendees \
  -H "Authorization: Bearer <TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{"name":"John","email":"john@test.com"}'

# Crear reserva
curl -X POST http://localhost:8080/api/reservations \
  -H "Authorization: Bearer <TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{"attendeeId":1,"eventId":1}'

# Listar reservas
curl http://localhost:8080/api/reservations \
  -H "Authorization: Bearer <TOKEN>"

# Cancelar reserva
curl -X PUT http://localhost:8080/api/reservations/1/cancel \
  -H "Authorization: Bearer <TOKEN>"
```

---

## 🧪 Ejecutar Tests

```powershell
# Solo tests
mvn test

# Con cobertura (abre después target/site/jacoco/index.html)
mvn clean test jacoco:report
```

---

## 📚 Archivos Importantes

| Archivo | Propósito |
|---------|-----------|
| `pom.xml` | Dependencias Maven |
| `README.md` | Documentación completa |
| `COMPILAR_Y_EJECUTAR.md` | Guía paso a paso |
| `events-api.postman_collection.json` | Todos los endpoints en Postman |
| `src/main/resources/application.yml` | Configuración (Cognito URL) |
| `RESUMEN_PROYECTO.md` | Estado y estructura |

---

## 🔧 Troubleshooting

### Maven no encontrado
```powershell
# Agregar Maven al PATH
$env:PATH += ';C:\apache-maven\bin'

# Verificar
mvn --version
```

### Puerto 8080 en uso
```powershell
# Cambiar puerto en application.yml:
server:
  port: 8081
```

### Test falla con "No tests found"
```powershell
# Asegúrate que los archivos existen:
# src/test/kotlin/com/pucetec/events/services/
#   - EventServiceTest.kt
#   - AttendeeServiceTest.kt
#   - ReservationServiceTest.kt
```

### Java no encontrado
```powershell
# Verificar
java -version

# Instalar si es necesario: https://adoptium.net/
```

---

## 📊 Estados HTTP Esperados

| Endpoint | Método | Sin Token | Con Token | Descripción |
|----------|--------|-----------|-----------|-------------|
| `/api/events` | GET | 200 ✅ | 200 ✅ | Público |
| `/api/events` | POST | 401 ❌ | 201 ✅ | Privado |
| `/api/reservations` | POST | 401 ❌ | 201 ✅ | Privado |
| `/api/reservations` | GET | 401 ❌ | 200 ✅ | Privado |

---

## 💾 Estructura de Carpetas (Generada)

```
tarea 07/
├── pom.xml
├── README.md
├── COMPILAR_Y_EJECUTAR.md
├── RESUMEN_PROYECTO.md
├── events-api.postman_collection.json
├── .gitignore
├── src/
│   ├── main/
│   │   ├── kotlin/com/pucetec/events/
│   │   │   ├── EventsApplication.kt
│   │   │   ├── config/SecurityConfig.kt
│   │   │   ├── controllers/
│   │   │   ├── dto/
│   │   │   ├── entities/
│   │   │   ├── exceptions/
│   │   │   ├── mappers/
│   │   │   ├── repositories/
│   │   │   └── services/
│   │   └── resources/application.yml
│   └── test/
│       └── kotlin/com/pucetec/events/services/
│           ├── EventServiceTest.kt
│           ├── AttendeeServiceTest.kt
│           └── ReservationServiceTest.kt
├── evidencias/
│   └── README.md
└── .mvn/ (opcional)
```

---

## ⚡ Comandos Útiles

```powershell
# Limpiar build
mvn clean

# Solo compilar
mvn compile

# Ejecutar tests
mvn test

# Ejecutar un test específico
mvn test -Dtest=EventServiceTest

# Build completo (JAR)
mvn package

# Ejecutar aplicación directamente
mvn spring-boot:run

# Ejecutar aplicación con puerto diferente
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8081"

# Descargar dependencias
mvn dependency:resolve

# Ver árbol de dependencias
mvn dependency:tree

# Limpiar y compilar desde cero
mvn clean install -DskipTests
```

---

## 🎯 Checklist Final

- [ ] Compilar sin errores: `mvn clean compile -DskipTests`
- [ ] Ejecutar aplicación: `mvn spring-boot:run`
- [ ] GET /api/events → 200 (sin token)
- [ ] POST /api/reservations (sin token) → 401
- [ ] Obtener token de Cognito
- [ ] POST /api/reservations (con token) → 201
- [ ] Ejecutar tests: `mvn test`
- [ ] Generar cobertura: `mvn jacoco:report` → 100%
- [ ] Importar Postman: `events-api.postman_collection.json`
- [ ] Capturar pantallas: 5 evidencias
- [ ] Crear repo GitHub: `ae_puce_2026_[nrc]_[nombre]_[apellido]`
- [ ] Push del código + evidencias
- [ ] Entregar link del repositorio

---

## 📞 Soporte

Si hay errores, revisa:
1. `README.md` - Documentación completa
2. `COMPILAR_Y_EJECUTAR.md` - Guía paso a paso
3. `RESUMEN_PROYECTO.md` - Estado y estructura
4. `evidencias/README.md` - Cómo capturar pantallas
5. Logs de Maven: `mvn clean compile -X` (verbose)

---

**Versión:** 1.0.0
**Fecha:** 2026-07-03
**Paquete:** `com.pucetec.events`
