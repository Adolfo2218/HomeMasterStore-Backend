# Auditoría de inventario: actualización administrativa

## Cambio aplicado

`ProductoService.actualizar()` ahora recupera el producto mediante `ProductoRepository.findByIdForUpdate()` en lugar de `findById()`. Como `ProductoService` está anotado con `@Transactional`, el bloqueo pesimista se mantiene durante la actualización y se libera al confirmar o revertir la transacción.

Esto serializa la edición administrativa del producto con las compras y reposiciones que ya usan el mismo bloqueo de fila. La edición sigue permitiendo que ADMIN establezca manualmente el stock solicitado; el valor se valida como no negativo en `ProductoController.ProductoRequest`.

## Validación pendiente en el equipo

Ejecutar `mvn test` y luego probar en MySQL: editar stock desde ADMIN, comprar el mismo producto y comprobar que el resultado final corresponde al orden de operaciones. Las pruebas de concurrencia real aún deben ejecutarse antes de declarar esta área completamente verificada.
