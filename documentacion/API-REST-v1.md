# API REST – Home Master Store (v1)

Base local: `http://localhost:8080/api/v1`  
Swagger UI: `http://localhost:8080/swagger-ui.html`

## Autenticación

- `POST /api/auth/registro`
- `POST /api/auth/login`
- `POST /api/auth/refresh`
- `POST /api/auth/logout`
- Enviar el token de acceso en `Authorization: Bearer <token>` para endpoints protegidos.

## Productos

- `GET /productos?categoria=Semillas`
- `GET /productos/{id}`
- `POST /productos` (ADMIN)
- `PUT /productos/{id}` (ADMIN)
- `DELETE /productos/{id}` (ADMIN)

Ejemplo de creación/actualización:

```json
{
  "nombre": "Semillas de tomate",
  "descripcion": "Sobre de semillas para huerto",
  "precio": 2490,
  "imagen": "img/1.jpg",
  "categoria": "Semillas",
  "stock": 40,
  "etiqueta": "Nuevo"
}
```

## Categorías

- `GET /categorias`
- `POST /categorias` (ADMIN)
- `PUT /categorias/{id}` (ADMIN)
- `DELETE /categorias/{id}` (ADMIN)

## Usuarios

- `GET /usuarios` (ADMIN)
- `POST /usuarios` (ADMIN)
- `PUT /usuarios/{id}` (ADMIN)
- `PATCH /usuarios/{id}/estado` (ADMIN)
- `DELETE /usuarios/{id}` (ADMIN)

## Órdenes

- `POST /ordenes` (CLIENTE): crea una orden a partir de `direccionEntrega` e `items`.
- `GET /ordenes` (ADMIN/VENDEDOR/CLIENTE): lista todas las órdenes para ADMIN y VENDEDOR; CLIENTE solo ve las propias.
- `GET /ordenes/{id}`: detalle de orden con control de propiedad para CLIENTE.
- `PUT /ordenes/{id}` (ADMIN): actualiza dirección y estado.
- `PATCH /ordenes/{id}/estado` (ADMIN): actualiza estado.
- `DELETE /ordenes/{id}` (ADMIN): elimina orden no entregada; repone stock cuando corresponde.

Ejemplo de compra:

```json
{
  "direccionEntrega": "Av. Los Jardines 123, Melipilla",
  "items": [
    { "productoId": 1, "cantidad": 2 },
    { "productoId": 5, "cantidad": 1 }
  ]
}
```

El backend calcula el total usando los precios guardados y valida stock. No confía en precios enviados por el navegador.

## Errores

Las validaciones devuelven HTTP 400 con el campo que falló. Errores de negocio pueden devolver 404 (no encontrado), 409 (conflicto, por ejemplo stock insuficiente) y 401 (token inválido o sesión expirada). El cuerpo incluye `status`, `error` y `message`; los errores de validación incluyen `fields`.
