# PoC Control de Acceso Basado en Roles (RBAC)

Prueba de concepto de autenticación y autorización centralizada utilizando **Keycloak 24**, **Spring Boot 3** y **Angular 17**, con orquestación automatizada del ciclo de vida mediante **Cline** (`.clinerules`).

## Arquitectura y Puertos
- **Keycloak 24 (Docker):** `http://localhost:8080` (Realm: `POC-REALM`)
- **Backend (Spring Boot 3):** `http://localhost:8082`
- **Frontend (Angular 17):** `http://localhost:4200`

## Credenciales de Prueba
| Usuario | Contraseña | Roles Asignados | Acceso |
| :--- | :--- | :--- | :--- |
| `usuario_user` | `123` | `ROLE_USER` | Endpoint Usuario (`200 OK`), Endpoint Admin (`403 Forbidden`) |
| `usuario_admin` | `123` | `ROLE_ADMIN`, `ROLE_USER` | Ambos endpoints (`200 OK`) |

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
