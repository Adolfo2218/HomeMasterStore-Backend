# Especificación de Requisitos de Software (ERS)

**Proyecto:** Home Master Store  
**Asignatura:** DSY1104 – Desarrollo Fullstack II  
**Versión:** 1.1 – preparación de entrega de correcciones  
**Arquitectura:** React + Spring Boot + persistencia relacional

> Este documento consolida los requisitos funcionales y de calidad que se reflejan en el código de esta versión. Los precios y productos incluidos en el catálogo inicial son datos demostrativos de reemplazo; deben cotejarse con el catálogo real del negocio antes de presentar la entrega definitiva.

## 1. Propósito y alcance

Home Master Store es una aplicación web de comercio electrónico para consultar productos de jardinería, agregarlos a un carrito y registrar compras con dirección de despacho. El backend administra usuarios, productos, categorías, stock y órdenes. El pago externo no está conectado: la confirmación de compra es una simulación académica, pero la orden sí se registra en la base de datos y el stock se descuenta.

## 2. Perfiles y permisos

| Perfil | Permisos |
|---|---|
| ADMIN | Administración de usuarios, productos, categorías y órdenes; consulta y actualización de órdenes. |
| VENDEDOR | Consulta de catálogo, lista de órdenes y detalle de cada orden. No puede crear compras, administrar usuarios ni modificar productos u órdenes. |
| CLIENTE | Consulta de tienda, carrito, checkout, registro de compras y consulta de sus propias órdenes. |

Los permisos se verifican en Spring Security. React también restringe las rutas y opciones visibles según el perfil; la interfaz no reemplaza la autorización del backend.

## 3. Requisitos funcionales

### RF-01 – Autenticación
- El sistema permite registrar clientes e iniciar/cerrar sesión.
- Las contraseñas se almacenan mediante BCrypt.
- La autenticación utiliza JWT de acceso de corta duración.
- El refresh token se mantiene en cookie HttpOnly y se rota al renovar la sesión.
- Un token inválido, expirado o asociado a una cuenta deshabilitada debe producir HTTP 401 en recursos protegidos.

### RF-02 – Administración de usuarios
- ADMIN puede listar, crear, actualizar y eliminar usuarios.
- ADMIN puede asignar los perfiles CLIENTE, VENDEDOR y ADMIN.
- ADMIN puede habilitar o deshabilitar cuentas.
- El sistema impide deshabilitar o eliminar la propia cuenta administrativa y protege la existencia de al menos un administrador activo.
- Las cuentas asociadas a órdenes no se eliminan físicamente; deben deshabilitarse.

### RF-03 – Catálogo, productos y categorías
- Los usuarios pueden consultar productos y filtrar por categoría.
- Cada producto tiene nombre, descripción, precio, imagen, categoría, stock y etiqueta opcional.
- Las categorías se almacenan como entidad relacional y no como texto libre en el modelo principal.
- ADMIN puede crear, leer, actualizar y eliminar productos y categorías.
- El precio debe ser mayor que cero y el stock debe ser un entero igual o superior a cero.

### RF-04 – Carrito
- El cliente puede agregar productos al carrito.
- El cliente puede cambiar cantidades, eliminar líneas y vaciar el carrito.
- El carrito conserva su contenido en localStorage.
- El total se calcula utilizando precio unitario por cantidad y se presenta en pesos chilenos.

### RF-05 – Checkout y órdenes
- CLIENTE debe ingresar dirección de entrega y confirmar el pedido.
- React envía identificadores de producto y cantidades; el backend vuelve a calcular los importes con los precios persistidos.
- El backend valida existencia de productos y stock disponible.
- El backend registra una orden y sus detalles, guarda el precio unitario histórico y descuenta stock dentro de una transacción.
- El cliente ve un resultado de compra exitosa o un mensaje de compra no registrada.
- CLIENTE solo consulta sus propias órdenes.
- VENDEDOR y ADMIN pueden consultar todas las órdenes y sus detalles.
- ADMIN puede actualizar el estado y eliminar órdenes según las reglas de negocio.

### RF-06 – Estados de orden

Estados disponibles: `RECIBIDA`, `PREPARACION`, `ENVIADA`, `ENTREGADA` y `CANCELADA`. Al cancelar una orden o eliminar una orden no entregada, se repone el stock. No se permite eliminar una orden entregada.

## 4. Modelo de datos

- **usuarios:** identidad, datos de contacto, hash de contraseña, rol y estado.
- **categorias:** nombre único y descripción.
- **productos:** datos del catálogo, precio, stock y referencia a categoría.
- **ordenes:** cliente, dirección de entrega, total, estado y fecha.
- **detalle_ordenes:** orden, producto, nombre histórico, cantidad, precio unitario y subtotal.
- **sesiones_refresh:** hash del refresh token, usuario asociado y vencimiento.

Relaciones principales:
- Una categoría puede clasificar muchos productos.
- Un cliente puede registrar muchas órdenes.
- Una orden contiene uno o más detalles.
- Cada detalle referencia un producto y conserva una copia del nombre y precio aplicados al momento de la compra.

## 5. Requisitos no funcionales

- Frontend modular construido con React y Vite.
- Backend REST construido con Spring Boot y Java 17.
- Persistencia mediante Spring Data JPA.
- Comunicación JSON sobre HTTP.
- Validación de datos de entrada y mensajes de error descriptivos.
- Rutas de API versionadas bajo `/api/v1`.
- Documentación interactiva en Swagger UI.
- Control de acceso por roles en el backend y la interfaz.
- No se almacenan JWT de acceso en localStorage.

## 6. Endpoints principales

| Método | Endpoint | Acceso | Descripción |
|---|---|---|---|
| GET | `/api/v1/productos` | Público | Listar y filtrar catálogo. |
| GET | `/api/v1/productos/{id}` | Público | Detalle de producto. |
| POST | `/api/v1/productos` | ADMIN | Crear producto. |
| PUT | `/api/v1/productos/{id}` | ADMIN | Actualizar producto. |
| DELETE | `/api/v1/productos/{id}` | ADMIN | Eliminar producto sin órdenes asociadas. |
| GET/POST/PUT/DELETE | `/api/v1/categorias` | Lectura pública; escritura ADMIN | CRUD de categorías. |
| GET/POST/PUT/DELETE | `/api/v1/usuarios` | ADMIN | CRUD de usuarios. |
| POST | `/api/v1/ordenes` | CLIENTE | Registrar compra. |
| GET | `/api/v1/ordenes` | ADMIN, VENDEDOR, CLIENTE | Listar órdenes según rol. |
| GET | `/api/v1/ordenes/{id}` | ADMIN, VENDEDOR, CLIENTE propietario | Consultar detalle. |
| PUT/PATCH/DELETE | `/api/v1/ordenes/{id}` | ADMIN | Actualizar o eliminar orden. |

Las rutas antiguas `/api/...` se mantienen como alias de compatibilidad. La documentación principal y la interfaz usan `/api/v1/...`.

## 7. Restricciones y pendientes conocidos

1. La conexión H2 permanece como configuración predeterminada mientras se espera confirmación docente de los datos de MySQL. El perfil `mysql` está preparado y requiere variables `DB_URL`, `DB_USER` y `DB_PASSWORD`.
2. No se integra una pasarela de pago real; la compra es una simulación que registra la orden.
3. El catálogo inicial contiene nombres y precios demostrativos para eliminar los registros de relleno y precios cero de la versión anterior. Deben reemplazarse por el catálogo y precios reales acordados por el equipo.
4. La migración de la base H2 anterior conserva la columna de categoría de texto para compatibilidad, mientras incorpora la relación con la tabla `categorias`.
