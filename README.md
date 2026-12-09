# Prueba de Concepto (PoC) - Seguridad RBAC con Keycloak, Spring Boot y Angular

Esta Prueba de Concepto implementa un sistema completo de Control de Acceso Basado en Roles (**RBAC**) utilizando **Keycloak 24** como proveedor de identidad, **Spring Boot 3** como servidor de recursos protegido por JWT y **Angular 17** como aplicación cliente Single Page Application (SPA).

---

## 🏗️ Arquitectura de la Solución

```
+------------------+         Login / Tokens         +--------------------+
|  Angular 17 SPA  | <----------------------------> |    Keycloak 24     |
|   (Puerto 4200)  |                                |   (Puerto 8080)    |
+------------------+                                +--------------------+
         |                                                    |
         | HTTP GET con Bearer Token                          |
         v                                                    |
+------------------------------------+                        |
|        Spring Boot 3 Backend       | <----------------------+
|           (Puerto 8082)            |     Valida Firma JWT
|  - /api/user (ROLE_USER)           |     e Issuer (Issuer-URI)
|  - /api/admin (ROLE_ADMIN)         |
+------------------------------------+
```

---

## 🔑 Credenciales de Prueba

Keycloak se inicializa automáticamente con el realm `poc-realm` y los siguientes usuarios:

1. **Usuario Normal (`usuario_user`)**:
   - **Contraseña:** `123`
   - **Roles asignados:** `ROLE_USER`
   - **Resultado esperado:** Acceso concedido a `/api/user` (200 OK). Acceso denegado a `/api/admin` (403 Forbidden).

2. **Administrador (`usuario_admin`)**:
   - **Contraseña:** `123`
   - **Roles asignados:** `ROLE_ADMIN`, `ROLE_USER`
   - **Resultado esperado:** Acceso concedido tanto a `/api/user` como a `/api/admin` (200 OK).

---

## 🚀 Instrucciones de Ejecución

### 1. Iniciar Keycloak (Docker)
En la raíz del proyecto (`poc-rbac`), asegúrate de que el puerto `8080` esté libre y levanta el contenedor con Docker Compose:
```bash
docker compose up -d
```
*(Puedes verificar que Keycloak esté listo accediendo a http://localhost:8080).*

### 2. Ejecutar el Backend (Spring Boot en puerto 8082)
Navega a la carpeta `./backend` y arranca la aplicación con Maven Wrapper:
```bash
cd backend
./mvnw.cmd spring-boot:run
```

### 3. Ejecutar el Frontend (Angular en puerto 4200)
Navega a la carpeta `./frontend` y arranca el servidor de desarrollo de Angular:
```bash
cd frontend
npx ng serve --port 4200
```

Abre tu navegador e ingresa a **`http://localhost:4200`**. La aplicación te redirigirá automáticamente a la pantalla de login de Keycloak. Una vez autenticado, podrás visualizar tus roles y probar los endpoints protegidos con respuesta visual en tiempo real.
