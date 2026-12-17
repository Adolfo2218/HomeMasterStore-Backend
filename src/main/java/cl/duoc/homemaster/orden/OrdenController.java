package cl.duoc.homemaster.orden;

import cl.duoc.homemaster.usuario.Usuario;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@RestController @RequestMapping({"/api/v1/ordenes","/api/ordenes"})
@Tag(name="Órdenes", description="Registro y seguimiento de compras")
@SecurityRequirement(name="bearerAuth")
public class OrdenController {
    public record ItemRequest(@NotNull Long productoId, @NotNull Integer cantidad) {}
    public record CrearRequest(@jakarta.validation.constraints.NotBlank String direccionEntrega, @jakarta.validation.constraints.NotEmpty List<@Valid ItemRequest> items) {}
    public record EstadoRequest(@NotNull EstadoOrden estado) {}
    public record ActualizarRequest(@jakarta.validation.constraints.NotBlank @jakarta.validation.constraints.Size(max=300) String direccionEntrega, EstadoOrden estado) {}
    public record DetalleResponse(Long id, Long productoId, String nombreProducto, Integer cantidad, BigDecimal precioUnitario, BigDecimal subtotal) {}
    public record OrdenResponse(Long id, Long clienteId, String cliente, String correo, String direccionEntrega, BigDecimal total, EstadoOrden estado, Instant creadaEn, List<DetalleResponse> detalles) {}
    private final OrdenService servicio;
    public OrdenController(OrdenService servicio){this.servicio=servicio;}
    private OrdenResponse dto(Orden o){return new OrdenResponse(o.getId(),o.getCliente().getId(),o.getCliente().getNombre()+" "+o.getCliente().getApellidos(),o.getCliente().getCorreo(),o.getDireccionEntrega(),o.getTotal(),o.getEstado(),o.getCreadaEn(),o.getDetalles().stream().map(d->new DetalleResponse(d.getId(),d.getProducto().getId(),d.getNombreProducto(),d.getCantidad(),d.getPrecioUnitario(),d.getSubtotal())).toList());}
    @PostMapping @ResponseStatus(HttpStatus.CREATED) @Operation(summary="Registrar compra",description="Valida stock, registra la orden y sus detalles, y descuenta las unidades compradas.")
    public OrdenResponse crear(@Valid @RequestBody CrearRequest r,@AuthenticationPrincipal Usuario usuario){return dto(servicio.crear(usuario,new OrdenService.CrearOrden(r.direccionEntrega(),r.items().stream().map(i->new OrdenService.ItemCompra(i.productoId(),i.cantidad())).toList())));}
    @GetMapping @Operation(summary="Listar órdenes",description="ADMIN y VENDEDOR ven todas las órdenes; CLIENTE solo sus propias compras.")
    public List<OrdenResponse> listar(@AuthenticationPrincipal Usuario usuario){return servicio.listar(usuario).stream().map(this::dto).toList();}
    @GetMapping("/{id}") @Operation(summary="Ver detalle de orden",description="Devuelve cabecera y líneas de la orden respetando la propiedad del cliente.")
    public OrdenResponse obtener(@PathVariable Long id,@AuthenticationPrincipal Usuario usuario){return dto(servicio.obtener(id,usuario));}
    @PutMapping("/{id}") @Operation(summary="Actualizar orden",description="Actualiza dirección de entrega y estado de una orden existente.")
    public OrdenResponse actualizar(@PathVariable Long id,@Valid @RequestBody ActualizarRequest r){return dto(servicio.actualizarDatos(id,r.direccionEntrega(),r.estado()));}
    @PatchMapping("/{id}/estado") @Operation(summary="Actualizar estado",description="Actualiza el estado de preparación o entrega de una orden.")
    public OrdenResponse estado(@PathVariable Long id,@Valid @RequestBody EstadoRequest r){return dto(servicio.cambiarEstado(id,r.estado()));}
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @Operation(summary="Eliminar orden",description="Elimina una orden; operación reservada al administrador.")
    public void eliminar(@PathVariable Long id){servicio.eliminar(id);}
}
