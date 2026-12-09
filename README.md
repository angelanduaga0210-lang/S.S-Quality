# PoC Control de Acceso Basado en Roles (RBAC) y Granularidad de Campos

Prueba de concepto de autenticación y autorización centralizada utilizando **Keycloak 24**, **Spring Boot 3** y **Angular 17**, con orquestación automatizada del ciclo de vida mediante **Cline** (`.clinerules`).

## Arquitectura y Puertos
- **Keycloak 24 (Docker):** `http://localhost:8080` (Realm: `POC-REALM`)
- **Consola Administrativa de Keycloak:** `http://localhost:8080/admin`
- **Backend (Spring Boot 3):** `http://localhost:8082`
- **Frontend (Angular 17):** `http://localhost:4200`

## Credenciales de Acceso

### 1. Administración de Keycloak
- **URL:** `http://localhost:8080/admin`
- **Usuario:** `admin`
- **Contraseña:** `admin`
*(Selecciona el realm **`POC-REALM`** en el menú desplegable superior izquierdo para gestionar usuarios, atributos de perfil y roles).*

### 2. Usuarios de Prueba (Aplicación Angular)
| Usuario | Contraseña | Roles Asignados | Alcance en Endpoints y Campos |
| :--- | :--- | :--- | :--- |
| `usuario_user` | `123` | `ROLE_USER` | Endpoint Usuario (`200 OK`), Endpoint Admin (`403 Forbidden`). En `/api/datos-cliente` ve **solo su propio registro** con `telefono` y `numero_empleado`. |
| `usuario_user2` | `123` | `ROLE_USER` | Endpoint Usuario (`200 OK`), Endpoint Admin (`403 Forbidden`). En `/api/datos-cliente` ve **solo su propio registro** con `telefono` y `numero_empleado`. |
| `usuario_admin` | `123` | `ROLE_ADMIN`, `ROLE_USER` | Ambos endpoints (`200 OK`). En `/api/datos-cliente` consulta a **todos los usuarios registrados** con sus campos completos (`telefono`, `numero_empleado`, `saldo`, `numero_cuenta`, `rfc`). |

## Prueba de Granularidad de Datos (`GET /api/datos-cliente`)
Esta implementación demuestra el alcance real de Keycloak para escenarios financieros o empresariales:
1. **Atributos en Keycloak (*User Profile* y *Protocol Mappers*):** Se configuraron los campos personalizados `telefono`, `numero_empleado`, `saldo`, `numero_cuenta` y `rfc` dentro del perfil de usuario e inyectados en el token JWT.
2. **Filtrado en Backend (Spring Boot 3):**
   - Si el token contiene **`ROLE_USER`**, el servidor filtra los datos y devuelve únicamente el registro del usuario autenticado con sus campos básicos (`telefono` y `numero_empleado`).
   - Si el token contiene **`ROLE_ADMIN`**, el servidor consulta la API REST de Administración de Keycloak (`/admin/realms/POC-REALM/users`) y devuelve la tabla completa de todos los usuarios con sus datos sensibles.

## Ejecución Automatizada con IA (Cline)
El repositorio incluye el archivo `.clinerules` en la raíz para gestionar los servicios sin intervención manual:
1. Abre la carpeta raíz en **VS Code** con **Cline** en modo **`Act`** (con *Execute commands* activo en *Auto-approve*).
2. Escribe **`Prende`** en el chat de Cline para levantar Keycloak, Spring Boot y Angular automáticamente.
3. Ingresa a `http://localhost:4200` en tu navegador.
4. Escribe **`Apaga`** en el chat de Cline para liberar los puertos (`8082`, `4200`) y detener los contenedores.

## Ejecución Manual (Alternativa)
1. **Keycloak:** `docker compose up -d`
2. **Backend:** `cd backend && .\mvnw.cmd spring-boot:run`
3. **Frontend:** `cd frontend && npm start`
