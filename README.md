# HomeMasterStore – Backend

API REST de Home Master Store construida con Java 17 y Spring Boot 3.5.14.

## Requisitos
- JDK 17 o superior.
- Maven 3.9 o superior.
- Para la configuración local inicial se utiliza H2 en archivo.

## Ejecutar

Configura primero una clave JWT Base64 aleatoria de al menos 32 bytes en `HMS_JWT_SECRET`.

Windows PowerShell (ejemplo de variable; genera tu propia clave):

```powershell
$env:HMS_JWT_SECRET="<CLAVE_BASE64_DE_32_BYTES_O_MAS>"
mvn spring-boot:run
```

Linux/macOS:

```bash
export HMS_JWT_SECRET="<CLAVE_BASE64_DE_32_BYTES_O_MAS>"
mvn spring-boot:run
```

- API: `http://localhost:8080/api/v1`
- Swagger: `http://localhost:8080/swagger-ui.html`
- Consola H2 (desarrollo): `http://localhost:8080/h2-console`

## Perfiles

H2 permanece como perfil predeterminado mientras se confirma la configuración MySQL solicitada por el docente. El perfil MySQL está preparado en `application-mysql.properties` y requiere `DB_URL`, `DB_USER` y `DB_PASSWORD`:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```

No guardar contraseñas ni secretos reales en GitHub.

## Funcionalidades principales
- Autenticación JWT con refresh token en cookie HttpOnly.
- Roles ADMIN, VENDEDOR y CLIENTE.
- CRUD de usuarios, productos y categorías.
- Órdenes y detalle de compra con validación y descuento de stock transaccional.
- Endpoints versionados `/api/v1` y alias `/api` para compatibilidad.

## Pruebas

```bash
mvn clean test
```

Consulta `documentacion/ERS-HomeMasterStore.md`, `documentacion/API-REST-v1.md` y `documentacion/MATRIZ-RETROALIMENTACION-ENCARGO.md`.
