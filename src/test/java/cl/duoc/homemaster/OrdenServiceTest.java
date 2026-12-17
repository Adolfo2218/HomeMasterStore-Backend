package cl.duoc.homemaster;

import cl.duoc.homemaster.orden.Orden;
import cl.duoc.homemaster.orden.OrdenService;
import cl.duoc.homemaster.orden.EstadoOrden;
import cl.duoc.homemaster.producto.Producto;
import cl.duoc.homemaster.producto.ProductoRepository;
import cl.duoc.homemaster.usuario.Rol;
import cl.duoc.homemaster.usuario.Usuario;
import cl.duoc.homemaster.usuario.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class OrdenServiceTest {
    @Autowired OrdenService ordenService;
    @Autowired ProductoRepository productos;
    @Autowired UsuarioRepository usuarios;

    @Test
    void compraRegistraOrdenDetalleYDescuentaStock() {
        Usuario cliente = new Usuario();
        cliente.setNombre("Cliente"); cliente.setApellidos("Prueba");
        cliente.setCorreo("orden-test@homemaster.cl"); cliente.setPasswordHash("hash-test");
        cliente.setRol(Rol.CLIENTE); cliente.setHabilitado(true);
        cliente = usuarios.save(cliente);

        Producto producto = productos.findAll().get(0);
        int stockInicial = producto.getStock();
        OrdenService.CrearOrden solicitud = new OrdenService.CrearOrden(
            "Av. Prueba 123, Melipilla",
            List.of(new OrdenService.ItemCompra(producto.getId(), 2))
        );

        Orden orden = ordenService.crear(cliente, solicitud);

        assertNotNull(orden.getId());
        assertEquals(1, orden.getDetalles().size());
        assertEquals(2, orden.getDetalles().get(0).getCantidad());
        assertEquals(stockInicial - 2, productos.findById(producto.getId()).orElseThrow().getStock());
    }

    @Test
    void cancelarOrdenReponeStockYNoPermiteReponerDosVeces() {
        Usuario cliente = crearCliente("cancelar");
        Producto producto = productos.findAll().stream()
            .filter(p -> p.getStock() != null && p.getStock() > 0)
            .findFirst().orElseThrow();
        int stockInicial = producto.getStock();

        Orden orden = ordenService.crear(cliente, new OrdenService.CrearOrden(
            "Dirección de prueba",
            List.of(new OrdenService.ItemCompra(producto.getId(), 1))
        ));
        assertEquals(stockInicial - 1,
            productos.findById(producto.getId()).orElseThrow().getStock());

        Orden cancelada = ordenService.cambiarEstado(orden.getId(), EstadoOrden.CANCELADA);
        assertEquals(EstadoOrden.CANCELADA, cancelada.getEstado());
        assertEquals(stockInicial,
            productos.findById(producto.getId()).orElseThrow().getStock());

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
            () -> ordenService.cambiarEstado(orden.getId(), EstadoOrden.CANCELADA));
        assertEquals(409, error.getStatusCode().value());
        assertEquals(stockInicial,
            productos.findById(producto.getId()).orElseThrow().getStock());
    }

    @Test
    void eliminarOrdenCanceladaNoReponeStockNuevamente() {
        Usuario cliente = crearCliente("eliminar-cancelada");
        Producto producto = productos.findAll().stream()
            .filter(p -> p.getStock() != null && p.getStock() > 0)
            .findFirst().orElseThrow();
        int stockInicial = producto.getStock();

        Orden orden = ordenService.crear(cliente, new OrdenService.CrearOrden(
            "Dirección de prueba",
            List.of(new OrdenService.ItemCompra(producto.getId(), 1))
        ));
        ordenService.cambiarEstado(orden.getId(), EstadoOrden.CANCELADA);
        assertEquals(stockInicial, productos.findById(producto.getId()).orElseThrow().getStock());

        ordenService.eliminar(orden.getId());
        assertEquals(stockInicial, productos.findById(producto.getId()).orElseThrow().getStock());
    }

    private Usuario crearCliente(String sufijo) {
        Usuario cliente = new Usuario();
        cliente.setNombre("Cliente");
        cliente.setApellidos("Prueba");
        cliente.setCorreo("orden-" + sufijo + "-" + System.nanoTime() + "@homemaster.cl");
        cliente.setPasswordHash("hash-test");
        cliente.setRol(Rol.CLIENTE);
        cliente.setHabilitado(true);
        return usuarios.save(cliente);
    }

}
