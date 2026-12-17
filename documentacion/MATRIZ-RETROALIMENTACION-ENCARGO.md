# Matriz de correcciones – Evaluación Parcial 3 (solo encargo)

Fuente: Retroalimentación docente de Home Master Store, 03-12-2026, páginas 3 y 4. Esta matriz no incluye los indicadores de la presentación individual.

| Observación docente | Corrección preparada en el código | Estado / verificación pendiente |
|---|---|---|
| Faltan órdenes y detalle | Entidades `Orden` y `DetalleOrden`, repositorios, servicio y endpoints. | Implementado en código; ejecutar pruebas integradas localmente. |
| Falta stock | Campo stock, validaciones, bloqueo pesimista al confirmar compra y descuento/reposición transaccional. | Implementado en código. |
| Categorías como texto libre | Entidad `Categoria` y relación desde `Producto`; endpoints CRUD. | Implementado; se conserva columna de texto antigua solo para migrar H2. |
| Falta rol Vendedor y vista | Enum, autorización, menú restringido, listado y detalle de órdenes en modo consulta. | Implementado en código; probar con usuario VENDEDOR. |
| H2 por defecto; MySQL opcional | H2 se conserva temporalmente; perfil MySQL exige variables de entorno. | Pendiente activar tras confirmar datos del profesor. |
| Swagger sin descripciones | Resúmenes y descripciones en controladores y esquema Bearer JWT. | Implementado; comprobar Swagger UI en ejecución. |
| Errores sin mensajes | Respuestas estructuradas para validación, JSON incorrecto y errores de negocio. | Implementado en código. |
| Rutas sin versionado | Rutas `/api/v1/...`; alias `/api/...` conservados. | Implementado. |
| CRUD de usuarios incompleto | GET, POST, PUT, DELETE y cambio de estado; vistas de administración. | Implementado en código. |
| Compra no integrada | Checkout envía dirección, productos y cantidades; backend registra orden, detalle y descuenta stock. | Implementado; el pago externo sigue simulado. |
| Precios en pesos y cantidades del carrito | Formato CLP y control de cantidades. | Implementado. |
| Catálogo con precios cero y nombres de relleno | Semilla demostrativa con productos, precios positivos y stock; migración de registros antiguos. | Reemplazar los valores demostrativos por catálogo real antes de entregar. |
| ERS no entregado | Se incorpora `ERS-HomeMasterStore.md`. | Revisar y convertir a formato de entrega solicitado si corresponde. |

## Comandos de verificación

Backend:

```bash
mvn clean test
mvn spring-boot:run
```

Frontend:

```bash
npm ci
npm run build
npm test
```

Swagger: `http://localhost:8080/swagger-ui.html`.

**Limitación de esta preparación:** el entorno donde se generó esta versión no dispone de Maven ni pudo completar la instalación npm. La sintaxis de los archivos JSX fue comprobada, pero la compilación completa y las suites automatizadas deben ejecutarse localmente antes de entregar.
