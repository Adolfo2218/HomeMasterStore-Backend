package cl.duoc.homemaster.producto;

import cl.duoc.homemaster.categoria.Categoria;
import cl.duoc.homemaster.categoria.CategoriaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.dao.DataIntegrityViolationException;
import java.util.List;

@Service
@Transactional
public class ProductoService {
    private final ProductoRepository productos;
    private final CategoriaRepository categorias;
    public ProductoService(ProductoRepository productos, CategoriaRepository categorias) {
        this.productos = productos; this.categorias = categorias;
    }
    @Transactional(readOnly = true)
    public List<Producto> listar(String categoria) {
        return categoria == null || categoria.isBlank() ? productos.findAll() : productos.findByCategoria_NombreIgnoreCase(categoria);
    }
    @Transactional(readOnly = true)
    public Producto obtener(Long id) {
        return productos.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el producto solicitado"));
    }
    public Producto crear(Producto datos, String nombreCategoria) {
        datos.setCategoria(resolverCategoria(nombreCategoria));
        return productos.save(datos);
    }
    public Producto actualizar(Long id, Producto datos, String nombreCategoria) {
        // Serializa la edición administrativa con compras y reposiciones que usan
        // ProductoRepository.findByIdForUpdate(). La transacción de clase mantiene
        // el bloqueo hasta que se confirma la actualización.
        Producto actual = productos.findByIdForUpdate(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el producto solicitado"));
        actual.setNombre(datos.getNombre()); actual.setDescripcion(datos.getDescripcion());
        actual.setPrecio(datos.getPrecio()); actual.setImagen(datos.getImagen());
        actual.setCategoria(resolverCategoria(nombreCategoria)); actual.setStock(datos.getStock()); actual.setEtiqueta(datos.getEtiqueta());
        return productos.save(actual);
    }
    public void eliminar(Long id) {
        if (!productos.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el producto solicitado");
        try { productos.deleteById(id); productos.flush(); }
        catch (DataIntegrityViolationException ex) { throw new ResponseStatusException(HttpStatus.CONFLICT, "No se puede eliminar un producto que ya forma parte de una orden", ex); }
    }
    private Categoria resolverCategoria(String nombre) {
        if (nombre == null || nombre.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La categoría es obligatoria");
        return categorias.findByNombreIgnoreCase(nombre.trim())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "La categoría indicada no existe"));
    }
}
