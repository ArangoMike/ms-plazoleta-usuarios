# ms-plazoleta-usuarios

Microservicio de **usuarios y roles** del reto *Plazoleta de comidas* (Pragma).
Gestiona la creación de usuarios (administrador, propietario, empleado, cliente) y la autenticación.

## Stack
- Java 21 · Spring Boot 4.2 · Gradle 9
- PostgreSQL 18 (Docker)
- Spring Data JPA · MapStruct · Lombok
- Spring Security · OAuth2 Resource Server (JWT RS256 con Nimbus)
- OpenAPI / Swagger (springdoc)
- JUnit 5 · Mockito · JaCoCo

## Arquitectura
Arquitectura hexagonal (puertos y adaptadores):

```
domain/          → modelo, casos de uso y puertos (api / spi). Sin dependencias de frameworks.
application/     → DTOs, handlers y mappers. Orquesta entre infraestructura y dominio.
infrastructure/  → adaptadores: REST y seguridad (entrada), JPA, BCrypt y JWT (salida), configuración.
```

## Cómo correrlo
**Requisitos:** JDK 21 y Docker Desktop.

1. Copiar `.env.example` a `.env` y completar los valores.
2. Generar el par de llaves RSA para firmar los tokens (una sola vez, en **Git Bash** desde la raíz del proyecto):
   ```
   mkdir keys
   openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out keys/private.pem
   openssl pkey -in keys/private.pem -pubout -out keys/public.pem
   ```
   La carpeta `keys/` está en `.gitignore`: la llave privada **nunca** se versiona.
3. Levantar la base de datos:
   ```
   docker compose up -d
   ```
4. Compilar y ejecutar pruebas:
   ```
   ./gradlew build
   ```
5. Ejecutar la aplicación (`UsersApplication`) y abrir:
   http://localhost:8081/swagger-ui.html

Reporte de cobertura: `build/reports/jacoco/test/html/index.html`

## Autenticación
1. `POST /api/v1/auth/login` con `{"email": "...", "password": "..."}` devuelve un JWT.
2. Enviar el token en cada petición: `Authorization: Bearer <token>` (en Swagger, botón **Authorize**).

| Endpoint | Acceso |
|---|---|
| `POST /api/v1/auth/login` | Público |
| `POST /api/v1/users/owners` | Solo `ADMIN` |
| `GET /api/v1/users/{id}` | Cualquier usuario autenticado |
| Swagger (`/swagger-ui.html`, `/v3/api-docs`) | Público |

Respuestas: **401** si el token falta, es inválido o expiró; **403** si el rol no tiene permiso. Correo inexistente y clave incorrecta responden el mismo 401 para no revelar qué correos están registrados.

**Claims del token:** `iss` (`ms-plazoleta-users`), `sub` (id del usuario), `role`, `email`, `iat`, `exp` (1 hora por defecto, configurable con `JWT_EXPIRATION`).

**Administrador inicial (solo desarrollo):** `data.sql` crea `admin@plazoleta.com` / `Admin123*` si no existe. En un ambiente real esta credencial se debe cambiar o crear por otro medio.

## Decisiones técnicas
- **PostgreSQL en lugar de MySQL:** el reto permite cualquiera de los dos. El cambio solo afecta la capa `infrastructure`, el dominio no depende del motor.
- **Java 21 y Spring Boot 4.2:** versiones LTS/vigentes con soporte, en lugar de las del arquetipo base (Java 11, Boot 2.7).
- **Credenciales por variables de entorno:** ningún secreto se versiona. `.env` está ignorado y `.env.example` sirve de plantilla.
- **`open-in-view` desactivado:** la persistencia no se filtra hasta la capa web.
- **JWT firmado con RS256 (llaves asimétricas):** este servicio firma con la llave privada y los demás microservicios solo reciben la pública para verificar. Así ningún otro servicio puede emitir tokens (mínimo privilegio), a diferencia de HS256, donde quien verifica también puede firmar.
- **Autenticación sin estado:** no hay sesión en el servidor; cada petición se valida con la firma y la expiración del token, lo que permite escalar horizontalmente.
- **Rol en la configuración de seguridad, propiedad en el dominio:** el acceso por rol se declara en la `SecurityFilterChain`; las reglas que dependen de datos del negocio (por ejemplo, ser dueño de un restaurante) viven en los casos de uso.

## Flujo de trabajo
- Una rama por historia de usuario (`feature/HU-XX-descripcion`), integrada por Pull Request.
- Commits con [Conventional Commits](https://www.conventionalcommits.org/es/).