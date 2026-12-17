# Cambios de robustez - HomeMasterStore Backend

## Gestión concurrente de órdenes e inventario

- Se agregó `OrdenRepository.findByIdForUpdate()` con bloqueo pesimista para serializar modificaciones concurrentes de una misma orden.
- Las operaciones de cambio de estado, actualización y eliminación ahora obtienen la orden con bloqueo antes de actuar.
- La reposición de inventario ahora obtiene cada producto con `ProductoRepository.findByIdForUpdate()`, igual que el flujo de compra.
- Los productos se bloquean por ID ascendente al reponer stock para reducir el riesgo de interbloqueos.
- La creación de compras consolida líneas repetidas del mismo producto y bloquea los productos por ID ascendente.
- Se valida que la cantidad consolidada por producto no supere 99 unidades.
- Se agregaron pruebas de servicio para verificar que cancelar repone el stock una sola vez y que eliminar una orden ya cancelada no vuelve a reponerlo.

## Importante

- No se modificó el esquema de MySQL ni se eliminaron datos.
- No se modificó `docker-compose.yml`, los perfiles de base de datos ni las credenciales.
- No se ejecutaron las pruebas Maven en este entorno porque Maven no está instalado. Es necesario ejecutar `mvn test` en tu equipo antes de reemplazar el backend que ya tienes funcionando.
- Se recomienda respaldar la base de datos antes de aplicar cualquier actualización en el proyecto en uso.

## Archivos principales modificados

- `src/main/java/cl/duoc/homemaster/orden/OrdenRepository.java`
- `src/main/java/cl/duoc/homemaster/orden/OrdenService.java`
- `src/test/java/cl/duoc/homemaster/OrdenServiceTest.java`
