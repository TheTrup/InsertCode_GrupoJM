# InsertCode Ventas — Ventas y Distribución Móvil

**Asignatura:** DSY1105 Desarrollo de Aplicaciones Móviles · Evaluación Final Transversal (EFT) · DuocUC

Aplicación móvil nativa (**Kotlin + Jetpack Compose**, arquitectura **MVVM**) para gestionar pedidos, catálogo y rutas de entrega de la empresa InsertCode. Funciona junto a un **backend de 3 microservicios** (Node.js + SQLite) incluido en la carpeta `backend/`.

## Integrantes

| Integrante | Rol en el equipo |
| :--- | :--- |
| _(completar nombre 1)_ | _(ej: app móvil)_ |
| _(completar nombre 2)_ | _(ej: microservicios)_ |

## Funcionalidades

* **Login** con correo y contraseña, **registro** (solo correo + contraseña escrita 2 veces), **recuperación de contraseña** (código de 6 dígitos) y botón **Continuar con Google**.
* El botón principal de cada formulario está en una barra inferior fija: **siempre visible**, incluso con el teclado abierto.
* **5 botones de acción** en la barra inferior: Inicio, Pedidos, Catálogo, Ruta GPS y Perfil.
* **4 roles con privilegios distintos** (ADMIN, SUPERVISOR, VENDEDOR, REPARTIDOR), ver tabla más abajo.
* **Pedidos:** crear, editar, cambiar de estado, cancelar y eliminar (CRUD completo contra el microservicio).
* **Catálogo:** crear, editar y eliminar productos (solo ADMIN).
* **Ruta GPS:** usa el GPS del teléfono para ordenar las entregas por cercanía y abre la dirección en el mapa.
* **Perfil:** editar nombre y teléfono, foto con cámara o galería, ver permisos del rol.
* **Usuarios (ADMIN):** cambiar el rol o eliminar usuarios.
* Al **cerrar sesión** se borran el correo, la contraseña, el token, el usuario y la copia local de pedidos.
* Animaciones: logo y textos de entrada, transiciones entre pantallas, cambio animado entre pasos de recuperar contraseña, barras animadas del dashboard, tarjetas que se expanden.
* Formularios con íconos y mensajes de error visibles; **todas las validaciones están en la lógica** (`util/Validadores.kt` y ViewModels), no en los composables.

### Roles y privilegios

| Rol | Pedidos | Catálogo | Ruta / entregas | Usuarios |
| :--- | :--- | :--- | :--- | :--- |
| **ADMIN** | Todo | Crear / editar / eliminar | Todo | Cambiar rol / eliminar |
| **SUPERVISOR** | Crear, editar, aprobar, despachar, cancelar, eliminar | Solo ver | Ver | — |
| **VENDEDOR** | Crear, editar (pendientes), cancelar | Solo ver | Ver | — |
| **REPARTIDOR** | Solo ver | Solo ver | Salir a ruta / marcar entregada | — |

## Cómo se cumple cada punto técnico

| Requisito | Dónde está |
| :--- | :--- |
| **POO: clases, herencia, polimorfismo, excepciones** | `model/PerfilRol.kt` (clase abstracta `PerfilRol` y subclases `PerfilAdministrador`, `PerfilSupervisor`, `PerfilVendedor`, `PerfilRepartidor` que sobrescriben `permisos` y `siguienteEstado()`); `model/AppException.kt` (jerarquía `AppException` → `SinConexionException`, `NoAutorizadoException`, `ValidacionException`, `ServidorException`) |
| **Modularidad y MVVM** | `viewmodel/`, `repository/`, `data/`, `model/`, `ui/`, `navigation/`; inyección manual con `AppContainer` y `viewmodel/Fabrica.kt` |
| **Almacenamiento local vs externo** | **Local:** Room (`PedidoEntity` / `PedidoDao`: copia de pedidos para modo sin conexión) y DataStore (solo la IP del servidor). **Externo:** los 3 microservicios con su base SQLite |
| **2 recursos nativos** | **Cámara** (`PerfilScreen`, `FileProvider`) y **GPS** (`util/UbicacionHelper.kt`) |
| **Microservicios con BD activa y CRUD** | Carpeta `backend/` (ver abajo) |
| **API pública externa con Retrofit** | Open-Meteo (clima) en `data/remote/Apis.kt` → `ClimaApi`, se muestra en la pantalla Inicio |
| **Pruebas unitarias** | `app/src/test/` (JUnit + MockK + coroutines-test) sobre ViewModels, repositorios, validadores y roles |
| **APK firmado** | `keystore/insertcode.jks` + `signingConfigs` en `app/build.gradle.kts` |

## Backend: microservicios

Cada microservicio tiene su **propia base de datos SQLite** (se crea sola en `backend/data/`).

| Servicio | Puerto | Base de datos | Responsabilidad |
| :--- | :--- | :--- | :--- |
| `auth-service` | 8081 | `auth.db` | registro, login, Google, recuperar clave, perfil, usuarios |
| `catalogo-service` | 8082 | `catalogo.db` | productos (CRUD) y clientes |
| `pedidos-service` | 8083 | `pedidos.db` | pedidos (CRUD), estados, entregas, indicadores |

### Endpoints propios

**auth-service (8081)**

| Método | Ruta | Descripción |
| :--- | :--- | :--- |
| POST | `/auth/registro` | crea cuenta (`correo`, `clave`, `confirmarClave`) |
| POST | `/auth/login` | inicia sesión, devuelve token |
| POST | `/auth/google` | acceso con cuenta Google |
| POST | `/auth/recuperar` | genera código de 6 dígitos (10 min) |
| POST | `/auth/restablecer` | cambia la clave con el código |
| GET / PUT | `/perfil` | ver / modificar el perfil propio |
| GET | `/usuarios` | lista usuarios (ADMIN) |
| PUT | `/usuarios/:id/rol` | cambia el rol (ADMIN) |
| DELETE | `/usuarios/:id` | elimina usuario (ADMIN) |

**catalogo-service (8082)** — requiere token

| Método | Ruta | Descripción |
| :--- | :--- | :--- |
| GET | `/productos`, `/productos/:id` | consultar |
| POST / PUT / DELETE | `/productos`, `/productos/:id` | crear / editar / eliminar (ADMIN) |
| GET / POST | `/clientes` | listar / crear (ADMIN, SUPERVISOR) |

**pedidos-service (8083)** — requiere token

| Método | Ruta | Descripción |
| :--- | :--- | :--- |
| GET / POST | `/pedidos` | listar / crear |
| GET / PUT / DELETE | `/pedidos/:id` | consultar / editar (pendientes) / eliminar |
| PUT | `/pedidos/:id/estado` | cambia el estado (según rol) |
| GET | `/entregas` | lista de entregas |
| PUT | `/entregas/:id/estado` | PENDIENTE / EN_RUTA / ENTREGADA |
| GET | `/indicadores` | KPIs del dashboard |

### Endpoint externo

* **Open-Meteo** (sin clave): `GET https://api.open-meteo.com/v1/forecast?latitude=..&longitude=..&current=temperature_2m,wind_speed_10m,weather_code`
* Práctica heredada: JSONPlaceholder `https://jsonplaceholder.typicode.com/posts` (pantalla "API REST (Posts)" dentro de Perfil).

## Cómo ejecutar

### 1) Backend (requiere Node.js 22.13 o superior)

```bash
cd backend
npm install
npm start          # levanta los 3 servicios (8081, 8082, 8083)
npm test           # pruebas del backend
```

### 2) App Android

1. Abrir esta carpeta con **Android Studio** y esperar el *Gradle Sync*.
2. Ejecutar en un **emulador**: la app usa `10.0.2.2` (el PC visto desde el emulador). No hay que configurar nada.
3. En un **celular real**: PC y celular en la misma WiFi; en la pantalla de login tocar **"Servidor: …"** y escribir la IP del PC (ej: `192.168.1.20`).

**Usuarios de prueba** (clave `123456`): `admin@insertcode.cl`, `supervisor@insertcode.cl`, `vendedor@insertcode.cl`, `repartidor@insertcode.cl`.

### 3) Pruebas unitarias

```bash
./gradlew testDebugUnitTest
```

Para ver el porcentaje de cobertura: en Android Studio, clic derecho sobre `app/src/test` → **Run 'Tests in ...' with Coverage**.

### 4) APK firmado

* Keystore: `keystore/insertcode.jks` (alias `insertcode`; datos en `keystore.properties`).
* Generar: `./gradlew assembleRelease` → `app/build/outputs/apk/release/app-release.apk`.
* O desde Android Studio: *Build → Generate Signed App Bundle / APK → APK* y elegir `keystore/insertcode.jks`.
* El APK final debe quedar copiado en `release/InsertCode-Ventas.apk`.

> **Nota académica:** el `.jks` y sus claves se incluyen en el repositorio solo para que el docente pueda reproducir el APK firmado. En un proyecto real no se suben.

## Estructura

```text
├── app/src/main/java/com/example/insertcode_grupojm
│   ├── model/        # dominio, PerfilRol (herencia/polimorfismo), AppException
│   ├── data/         # local (Room, DataStore) y remote (Retrofit, DTOs)
│   ├── repository/   # Auth, Catálogo, Pedidos, Clima, Ajustes
│   ├── viewmodel/    # un ViewModel por pantalla + Fabrica
│   ├── ui/           # screen/, components/, theme/
│   ├── navigation/   # Screen, AppNavigation, NavigationViewModel
│   └── util/         # Validadores, Geo, UbicacionHelper, etc.
├── app/src/test/     # pruebas unitarias
├── backend/          # microservicios Node.js
├── keystore/         # insertcode.jks
└── release/          # APK firmado
```

## Evidencia de trabajo colaborativo

* **Repositorio GitHub:** _(pegar enlace público)_
* **Tablero Trello:** _(pegar enlace)_
* **Commits por integrante:** _(completar, por ejemplo con `git shortlog -sn`)_

| Integrante | Commits | Tareas en Trello |
| :--- | :--- | :--- |
| _(nombre 1)_ | | |
| _(nombre 2)_ | | |
