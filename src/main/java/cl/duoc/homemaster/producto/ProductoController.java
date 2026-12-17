package cl.duoc.homemaster.producto;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping({"/api/v1/productos", "/api/productos"})
@Tag(name = "Productos", description = "Consulta y administración del catálogo de productos")
public class ProductoController {
    public record ProductoRequest(@NotBlank @Size(max=120) String nombre, @Size(max=500) String descripcion,
        @NotNull @DecimalMin("0.01") BigDecimal precio, @NotBlank String imagen,
        @NotBlank String categoria, @NotNull @Min(0) Integer stock, String etiqueta) {}
    public record ProductoResponse(Long id, String nombre, String descripcion, BigDecimal precio,
        String imagen, String categoria, Long categoriaId, Integer stock, String etiqueta) {}
    private final ProductoService servicio;
    public ProductoController(ProductoService servicio) { this.servicio = servicio; }
    private ProductoResponse dto(Producto p) { return new ProductoResponse(p.getId(), p.getNombre(), p.getDescripcion(), p.getPrecio(), p.getImagen(), (p.getCategoria()==null?"Sin categoría":p.getCategoria().getNombre()), (p.getCategoria()==null?null:p.getCategoria().getId()), p.getStock(), p.getEtiqueta()); }

    @GetMapping @Operation(summary="Listar productos", description="Devuelve el catálogo completo o filtra por nombre de categoría.")
    public List<ProductoResponse> listar(@RequestParam(required=false) String categoria) { return servicio.listar(categoria).stream().map(this::dto).toList(); }
    @GetMapping("/{id}") @Operation(summary="Obtener producto", description="Busca un producto por su identificador.")
    public ProductoResponse obtener(@PathVariable Long id) { return dto(servicio.obtener(id)); }
    @PostMapping @SecurityRequirement(name="bearerAuth") @ResponseStatus(HttpStatus.CREATED) @Operation(summary="Crear producto", description="Crea un producto con precio positivo, categoría existente y stock no negativo.")
    public ProductoResponse crear(@Valid @RequestBody ProductoRequest r) { return dto(servicio.crear(convertir(r), r.categoria())); }
    @PutMapping("/{id}") @SecurityRequirement(name="bearerAuth") @Operation(summary="Actualizar producto", description="Reemplaza los datos editables del producto indicado.")
    public ProductoResponse actualizar(@PathVariable Long id, @Valid @RequestBody ProductoRequest r) { return dto(servicio.actualizar(id, convertir(r), r.categoria())); }
    @DeleteMapping("/{id}") @SecurityRequirement(name="bearerAuth") @ResponseStatus(HttpStatus.NO_CONTENT) @Operation(summary="Eliminar producto", description="Elimina un producto si no tiene detalles de órdenes asociados.")
    public void eliminar(@PathVariable Long id) { servicio.eliminar(id); }
    private Producto convertir(ProductoRequest r) { Producto p = new Producto(); p.setNombre(r.nombre().trim()); p.setDescripcion(r.descripcion()); p.setPrecio(r.precio()); p.setImagen(r.imagen().trim()); p.setStock(r.stock()); p.setEtiqueta(r.etiqueta()); return p; }
}
