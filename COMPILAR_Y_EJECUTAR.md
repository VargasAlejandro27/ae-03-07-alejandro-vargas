# Guía Rápida de Compilación y Ejecución

## Paso 1: Instalar Maven (si no está instalado)

### Opción A: Descargar Maven manualmente

1. Descarga Apache Maven 3.9.4 desde: https://maven.apache.org/download.cgi
2. Extrae el archivo ZIP
3. Agrega `{MAVEN_HOME}/bin` a tu PATH

### Opción B: Usar PowerShell (si tienes acceso a internet)

```powershell
$ProgressPreference = 'SilentlyContinue'
$url = 'https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.4/apache-maven-3.9.4-bin.zip'
$output = 'C:\temp\maven.zip'

# Descargar
Invoke-WebRequest -Uri $url -OutFile $output

# Extraer
Add-Type -AssemblyName System.IO.Compression.FileSystem
[System.IO.Compression.ZipFile]::ExtractToDirectory($output, 'C:\')

# Renombrar (opcional)
Rename-Item -Path 'C:\apache-maven-3.9.4' -NewName 'apache-maven' -Force

# Verificar
$env:PATH += ';C:\apache-maven\bin'
mvn --version
```

## Paso 2: Compilar el Proyecto

### Opción 1: Compilar SIN ejecutar tests
```bash
cd "C:\Users\Lenovo\Desktop\tarea 07"
mvn clean compile -DskipTests
```

### Opción 2: Compilar Y ejecutar tests
```bash
cd "C:\Users\Lenovo\Desktop\tarea 07"
mvn clean compile test
```

### Opción 3: Build completo (JAR)
```bash
cd "C:\Users\Lenovo\Desktop\tarea 07"
mvn clean package
```

## Paso 3: Ejecutar la Aplicación

### Opción 1: Con Maven
```bash
cd "C:\Users\Lenovo\Desktop\tarea 07"
mvn spring-boot:run
```

**Salida esperada:**
```
...
[main] s.b.w.e.t.TomcatWebServer : Tomcat started on port(s): 8080 (http) with context path ''
[main] c.p.events.EventsApplicationKt : Started EventsApplication in 5.123 seconds (JVM running for 5.456)
```

### Opción 2: Ejecutar directamente el JAR
```bash
cd "C:\Users\Lenovo\Desktop\tarea 07"
mvn clean package -DskipTests
java -jar target/events-1.0.0.jar
```

## Paso 4: Verificar que la Aplicación está Corriendo

Abre en tu navegador o ejecuta:
```bash
curl http://localhost:8080/api/events
```

**Respuesta esperada (array vacío al principio):**
```json
[]
```

## Paso 5: Generar Reporte de Cobertura

```bash
cd "C:\Users\Lenovo\Desktop\tarea 07"
mvn clean test jacoco:report
```

Luego abre: `target/site/jacoco/index.html`

Verifica que los services tengan:
- **EventService**: 100% Lines, 100% Branches
- **AttendeeService**: 100% Lines, 100% Branches
- **ReservationService**: 100% Lines, 100% Branches

## Problemas Comunes

### "Maven command not found"
**Solución:** Agrega el directorio `bin` de Maven al PATH:
```powershell
$env:PATH += ';C:\apache-maven\bin'
```

### "No compiler is provided"
**Solución:** Asegúrate que Java 17+ está instalado:
```bash
java -version
```

Debe mostrar algo como:
```
openjdk version "21.0.11" 2026-04-21 LTS
```

### "Connection refused" al compilar
**Solución:** Maven intenta descargar dependencias. Asegúrate de tener internet o agrega un proxy:
```bash
mvn clean compile -X
```

### Tests fallan con "No tests found"
**Solución:** Los tests están en `src/test/kotlin/`. Verifica que existan los archivos:
- `EventServiceTest.kt`
- `AttendeeServiceTest.kt`
- `ReservationServiceTest.kt`

## Estructura de Carpetas Esperada

```
c:\Users\Lenovo\Desktop\tarea 07\
├── pom.xml
├── README.md
├── events-api.postman_collection.json
├── src\
│   ├── main\kotlin\com\pucetec\events\
│   │   ├── EventsApplication.kt
│   │   ├── config\SecurityConfig.kt
│   │   ├── controllers\
│   │   ├── dto\
│   │   ├── entities\
│   │   ├── exceptions\
│   │   ├── mappers\
│   │   ├── repositories\
│   │   └── services\
│   ├── main\resources\
│   │   └── application.yml
│   └── test\kotlin\com\pucetec\events\services\
│       ├── EventServiceTest.kt
│       ├── AttendeeServiceTest.kt
│       └── ReservationServiceTest.kt
├── target\
│   ├── classes\ (después de compilar)
│   ├── test-classes\ (después de compilar tests)
│   └── site\jacoco\ (después de ejecutar cobertura)
└── .mvn\ (opcional, para Maven Wrapper)
```

## Comandos Útiles

| Comando | Descripción |
|---------|-------------|
| `mvn clean` | Limpia la carpeta `target/` |
| `mvn compile` | Compila el proyecto |
| `mvn test` | Ejecuta los tests |
| `mvn package` | Crea un JAR ejecutable |
| `mvn spring-boot:run` | Ejecuta la aplicación directamente |
| `mvn jacoco:report` | Genera reporte de cobertura |
| `mvn help:describe -Dplugin=compiler` | Muestra ayuda sobre el plugin compiler |

## Próximos Pasos

1. ✅ Compilar: `mvn clean compile -DskipTests`
2. ✅ Ejecutar: `mvn spring-boot:run`
3. ✅ Obtener token: Seguir instrucciones en README.md
4. ✅ Probar con Postman: Importar `events-api.postman_collection.json`
5. ✅ Tests: `mvn test`
6. ✅ Cobertura: `mvn jacoco:report`
