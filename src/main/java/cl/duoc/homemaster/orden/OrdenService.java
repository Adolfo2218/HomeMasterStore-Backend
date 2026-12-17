package cl.duoc.homemaster.orden;

import cl.duoc.homemaster.producto.Producto;
import cl.duoc.homemaster.producto.ProductoRepository;
import cl.duoc.homemaster.usuario.Usuario;
import cl.duoc.homemaster.usuario.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.*;

@Service
@Transactional
public class OrdenService {
    public record ItemCompra(Long productoId, Integer cantidad) {}
    public record CrearOrden(String direccionEntrega, List<ItemCompra> items) {}

    private final OrdenRepository ordenes;
    private final ProductoRepository productos;
    private final UsuarioRepository usuarios;

    public OrdenService(OrdenRepository ordenes, ProductoRepository productos, UsuarioRepository usuarios) {
        this.ordenes = ordenes;
        this.productos = productos;
        this.usuarios = usuarios;
    }

    public Orden crear(Usuario cliente, CrearOrden solicitud) {
        if (solicitud.direccionEntrega() == null || solicitud.direccionEntrega().isBlank()
                || solicitud.direccionEntrega().length() > 300) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Ingresa una dirección de entrega válida (máximo 300 caracteres)");
        }
        if (solicitud.items() == null || solicitud.items().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El carrito no contiene productos");
        }

        Usuario clienteActual = usuarios.findById(cliente.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                        "La cuenta del cliente ya no existe"));

        // Consolidar líneas repetidas y bloquear productos siempre en orden ascendente
        // para reducir el riesgo de interbloqueos entre compras simultáneas.
        SortedMap<Long, Integer> cantidades = new TreeMap<>();
        for (ItemCompra item : solicitud.items()) {
            if (item.productoId() == null || item.cantidad() == null
                    || item.cantidad() < 1 || item.cantidad() > 99) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Cada producto debe tener una cantidad entre 1 y 99");
            }
            int acumulada = cantidades.getOrDefault(item.productoId(), 0) + item.cantidad();
            if (acumulada > 99) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "La cantidad total de un producto no puede superar 99 unidades");
            }
            cantidades.put(item.productoId(), acumulada);
        }

        Orden orden = new Orden();
        orden.setCliente(clienteActual);
        orden.setDireccionEntrega(solicitud.direccionEntrega().trim());
        BigDecimal total = BigDecimal.ZERO;

        for (Map.Entry<Long, Integer> entrada : cantidades.entrySet()) {
            Producto producto = productos.findByIdForUpdate(entrada.getKey())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                            "Uno de los productos ya no existe"));
            int cantidad = entrada.getValue();
            if (producto.getStock() == null || producto.getStock() < cantidad) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Stock insuficiente para: " + producto.getNombre());
            }
            producto.setStock(producto.getStock() - cantidad);

            DetalleOrden detalle = new DetalleOrden();
            detalle.setProducto(producto);
            detalle.setNombreProducto(producto.getNombre());
            detalle.setCantidad(cantidad);
            detalle.setPrecioUnitario(producto.getPrecio());
            detalle.setSubtotal(producto.getPrecio().multiply(BigDecimal.valueOf(cantidad)));
            orden.agregarDetalle(detalle);
            total = total.add(detalle.getSubtotal());
        }

        orden.setTotal(total);
        return ordenes.save(orden);
    }

    @Transactional(readOnly = true)
    public List<Orden> listar(Usuario actor) {
        return actor.getRol().name().equals("CLIENTE")
                ? ordenes.findByCliente_IdOrderByCreadaEnDesc(actor.getId())
                : ordenes.findAllByOrderByCreadaEnDesc();
    }

    @Transactional(readOnly = true)
    public Orden obtener(Long id, Usuario actor) {
        Orden orden = ordenes.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Orden no encontrada"));
        if (actor.getRol().name().equals("CLIENTE")
                && !orden.getCliente().getId().equals(actor.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "No puedes consultar una orden de otro cliente");
        }
        return orden;
    }

    public Orden cambiarEstado(Long id, EstadoOrden estado) {
        if (estado == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Estado de orden obligatorio");
        }
        Orden orden = obtenerParaModificar(id);
        validarOrdenAbierta(orden);
        if (estado == EstadoOrden.CANCELADA) {
            reponerStock(orden);
        }
        orden.setEstado(estado);
        return ordenes.save(orden);
    }

    public Orden actualizarDatos(Long id, String direccion, EstadoOrden estado) {
        Orden orden = obtenerParaModificar(id);
        validarOrdenAbierta(orden);
        if (direccion == null || direccion.isBlank() || direccion.length() > 300) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La dirección de entrega es obligatoria y admite hasta 300 caracteres");
        }

        orden.setDireccionEntrega(direccion.trim());
        if (estado == EstadoOrden.CANCELADA) {
            reponerStock(orden);
            orden.setEstado(EstadoOrden.CANCELADA);
        } else if (estado != null) {
            orden.setEstado(estado);
        }
        return ordenes.save(orden);
    }

    public void eliminar(Long id) {
        Orden orden = obtenerParaModificar(id);
        if (orden.getEstado() == EstadoOrden.ENTREGADA) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede eliminar una orden que ya fue entregada");
        }
        if (orden.getEstado() != EstadoOrden.CANCELADA) {
            reponerStock(orden);
        }
        ordenes.delete(orden);
    }

    private Orden obtenerParaModificar(Long id) {
        return ordenes.findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Orden no encontrada"));
    }

    private void validarOrdenAbierta(Orden orden) {
        if (orden.getEstado() == EstadoOrden.CANCELADA || orden.getEstado() == EstadoOrden.ENTREGADA) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No se puede modificar una orden cerrada");
        }
    }

    private void reponerStock(Orden orden) {
        // Orden determinista de bloqueo para que dos cancelaciones con varios productos
        // no intenten bloquearlos en distinto orden.
        List<DetalleOrden> detalles = new ArrayList<>(orden.getDetalles());
        detalles.sort(Comparator.comparing(d -> d.getProducto().getId()));

        for (DetalleOrden detalle : detalles) {
            Long productoId = detalle.getProducto().getId();
            Producto producto = productos.findByIdForUpdate(productoId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT,
                            "No se pudo reponer el stock: el producto " + productoId + " ya no existe"));
            int stockActual = producto.getStock() == null ? 0 : producto.getStock();
            producto.setStock(stockActual + detalle.getCantidad());
        }
    }
}
