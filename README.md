# eScrims — Organizador de Scrimmages Competitivos

Aplicación de consola en Java puro (sin frameworks externos) que organiza torneos
de práctica (scrimmages) para equipos de e-sports, demostrando múltiples patrones
de diseño con trazas en consola.

## Requisitos

- Java 11 o superior (el proyecto usa Java 25.0.2)
- IntelliJ IDEA (recomendado) o compilación manual con `javac`

## Ejecutar desde IntelliJ

1. Abrir la carpeta `TPO Scrims` como proyecto existente.
2. En **File → Project Structure → Project**: seleccionar SDK `25.0.2` y output `out/`.
3. Crear una Run Configuration de tipo **Application**:
   - Main class: `Main`
   - VM options: `-Dfile.encoding=UTF-8`
   - Working directory: raíz del proyecto
4. Ejecutar con ▶.

## Compilar y ejecutar desde terminal (Windows)

```bash
# Compilar todas las clases de produccion
javac -encoding UTF-8 -d out -sourcepath . $(find escrims -name "*.java") Main.java

# Ejecutar
java -cp out -Dfile.encoding=UTF-8 Main
```

## Ejecutar los tests JUnit

### Agregar JUnit 5 en IntelliJ (sin Maven)

1. **File → Project Structure → Libraries → + → From Maven**
2. Buscar: `org.junit.jupiter:junit-jupiter:5.10.2` → agregar.
3. IntelliJ descarga los JARs automáticamente.
4. Marcar la carpeta `test/` como **Test Sources Root**
   (clic derecho → Mark Directory as → Test Sources Root).
5. Ejecutar los tests con clic derecho sobre la carpeta `test/` → **Run All Tests**.

### Desde terminal (con JARs descargados)

```bash
# Compilar tests (asumiendo JARs en lib/)
javac -encoding UTF-8 -cp "out;lib/junit-jupiter-api-5.10.2.jar" \
      -d out-test $(find test -name "*.java")

# Ejecutar con Console Launcher
java -cp "out;out-test;lib/*" \
     org.junit.platform.console.standalone.ConsoleLauncher \
     --scan-class-path
```

## Estructura del proyecto

```
TPO Scrims/
├── Main.java                        # Punto de entrada (8 demos)
├── notificaciones.properties        # Credenciales para modo PROD (no commitear)
├── escrims/
│   ├── typeobject/                  # Patrón Type Object (8 clases)
│   ├── domain/                      # Entidades y lógica de negocio
│   │   ├── state/                   # Patrón State (6 estados del scrimmage)
│   │   ├── strategy/                # Patrón Strategy (3 algoritmos de matchmaking)
│   │   ├── event/                   # Patrón Observer (DomainEventBus)
│   │   └── command/                 # Patrón Command (asignar rol, swap, undo)
│   ├── notification/
│   │   ├── adapter/                 # Patrón Adapter (Email/Discord/Push)
│   │   └── factory/                 # Patrón Abstract Factory (Dev/Prod)
│   ├── service/                     # Capa de servicios (interfaces + implementaciones)
│   ├── facade/                      # Patrón Facade (ScrimmageFacade)
│   └── controller/                  # Capa controlador (ScrimmageController)
└── test/
    └── escrims/
        ├── domain/strategy/         # Tests de las 3 estrategias
        ├── domain/state/            # Tests de transiciones de estado
        └── notification/            # Tests de las factories de notificadores
```

## Patrones de diseño implementados

| Patrón            | Clases principales                                              | Tag en consola   |
|-------------------|-----------------------------------------------------------------|------------------|
| State             | `Scrimmage` (contexto), 6 estados concretos                     | `[STATE]`        |
| Strategy          | `MatchmakingRangoStrategy`, `MatchmakingLatenciaStrategy`, `MatchmakingHistorialStrategy` | `[STRATEGY]` |
| Observer          | `DomainEventBus`, `NotificacionObserver`                        | `[OBSERVER]`     |
| Abstract Factory  | `DevNotifierFactory`, `ProdNotifierFactory`                     | `[FACTORY]`      |
| Command           | `AsignarRolCommand`, `SwapJugadoresCommand`, `GestorDeAcciones` | `[COMMAND]`      |
| Adapter           | `EmailNotifier`, `DiscordNotifier`, `PushNotifier`              | `[ADAPTER]`      |
| Facade            | `ScrimmageFacade`                                               | —                |
| Type Object       | `TrustFactor`, `CanalNotificacion`, `TipoNotificacion`, …       | —                |

## Configurar notificaciones reales (modo PROD)

Editar `notificaciones.properties` con las credenciales reales:

```properties
# Gmail: generar App Password en https://myaccount.google.com/apppasswords
email.usuario=tucuenta@gmail.com
email.password=xxxx xxxx xxxx xxxx

# Discord: Servidor → Canal → Editar → Integraciones → Webhooks
discord.webhook.url=https://discord.com/api/webhooks/ID/TOKEN

# Firebase FCM: Firebase Console → Proyecto → Cloud Messaging → Server Key
push.fcm.server.key=AAAAxxx:APA91b...
push.fcm.device.token=TOKEN_DEL_DISPOSITIVO
```

Luego cambiar en `Main.java`:
```java
// DevNotifierFactory  → modo desarrollo (imprime en consola)
// ProdNotifierFactory → modo producción (envía real)
NotifierFactory factory = new ProdNotifierFactory();
```

## Demos incluidos en Main.java

| Demo | Descripción                                                  |
|------|--------------------------------------------------------------|
| 1    | Ciclo completo de estados de un scrimmage                    |
| 2    | Postulaciones y llenado del lobby                            |
| 3    | Confirmaciones y transición a En Juego                       |
| 4    | Notificaciones via Observer + Factory (modo dev)             |
| 5    | Command: asignar rol y deshacer (undo)                       |
| 6    | Command: swap de jugadores entre equipos                     |
| 7    | Cancelación y eventos de dominio                             |
| 8    | Strategy: filtrado de candidatos no aptos por rango y latencia |
