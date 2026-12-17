package cl.duoc.homemaster.categoria;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@RestController @RequestMapping({"/api/v1/categorias","/api/categorias"})
@Tag(name="Categorías", description="Catálogo normalizado de categorías de productos")
public class CategoriaController {
    public record Request(@NotBlank @Size(max=80) String nombre, @Size(max=250) String descripcion) {}
    public record Response(Long id,String nombre,String descripcion) {}
    private final CategoriaRepository repo;
    public CategoriaController(CategoriaRepository repo){this.repo=repo;}
    private Response dto(Categoria c){return new Response(c.getId(),c.getNombre(),c.getDescripcion());}
    @GetMapping @Operation(summary="Listar categorías") public List<Response> listar(){return repo.findAll().stream().map(this::dto).toList();}
    @PostMapping @SecurityRequirement(name="bearerAuth") @ResponseStatus(HttpStatus.CREATED) @Operation(summary="Crear categoría") public Response crear(@Valid @RequestBody Request r){if(repo.findByNombreIgnoreCase(r.nombre()).isPresent())throw new ResponseStatusException(HttpStatus.CONFLICT,"La categoría ya existe");return dto(repo.save(new Categoria(r.nombre().trim(),r.descripcion())));}
    @PutMapping("/{id}") @SecurityRequirement(name="bearerAuth") @Operation(summary="Actualizar categoría") public Response actualizar(@PathVariable Long id,@Valid @RequestBody Request r){Categoria c=repo.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Categoría no encontrada"));repo.findByNombreIgnoreCase(r.nombre()).filter(otra->!otra.getId().equals(id)).ifPresent(otra->{throw new ResponseStatusException(HttpStatus.CONFLICT,"Ya existe una categoría con ese nombre");});c.setNombre(r.nombre().trim());c.setDescripcion(r.descripcion());return dto(repo.save(c));}
    @DeleteMapping("/{id}") @SecurityRequirement(name="bearerAuth") @ResponseStatus(HttpStatus.NO_CONTENT) @Operation(summary="Eliminar categoría") public void eliminar(@PathVariable Long id){if(!repo.existsById(id))throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Categoría no encontrada");try{repo.deleteById(id);repo.flush();}catch(Exception e){throw new ResponseStatusException(HttpStatus.CONFLICT,"No se puede eliminar una categoría que tiene productos",e);}}
}
