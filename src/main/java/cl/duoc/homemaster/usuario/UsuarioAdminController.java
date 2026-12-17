package cl.duoc.homemaster.usuario;

import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** API administrativa. El acceso ADMIN se valida en SecurityConfig, no en React. */
@RestController
@Tag(name="Usuarios", description="Administración de cuentas y perfiles del sistema")
@SecurityRequirement(name="bearerAuth")
@RequestMapping({"/api/v1/usuarios", "/api/usuarios"})
public class UsuarioAdminController {
    public record UsuarioVista(Long id, String nombre, String apellidos, String correo, Rol rol, boolean habilitado) {}
    public record CrearUsuario(
        @NotBlank String nombre,
        @NotBlank String apellidos,
        @NotBlank @Email String correo,
        @NotBlank @Size(min = 12, max = 128) String password,
        Rol rol
    ) {}
    public record CambiarEstado(boolean habilitado) {}

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;

    public UsuarioAdminController(UsuarioRepository usuarios, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.encoder = encoder;
    }

    private UsuarioVista vista(Usuario u) {
        return new UsuarioVista(u.getId(), u.getNombre(), u.getApellidos(), u.getCorreo(), u.getRol(), u.isHabilitado());
    }

    @GetMapping
    @Operation(summary="Listar usuarios", description="Devuelve los perfiles registrados sin exponer contraseñas.")
    @Transactional(readOnly = true)
    public List<UsuarioVista> listar() {
        return usuarios.findAll().stream()
            .sorted(Comparator.comparing(Usuario::getId))
            .map(this::vista).toList();
    }

    @PostMapping
    @Operation(summary="Crear usuario", description="Crea una cuenta y almacena la contraseña con BCrypt.")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public UsuarioVista crear(@Valid @RequestBody CrearUsuario datos) {
        String correo = datos.correo().strip().toLowerCase(Locale.ROOT);
        if (usuarios.existsByCorreo(correo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Correo ya registrado");
        }
        Usuario u = new Usuario();
        u.setNombre(datos.nombre().strip());
        u.setApellidos(datos.apellidos().strip());
        u.setCorreo(correo);
        u.setPasswordHash(encoder.encode(datos.password()));
        // Solo ADMIN puede invocar este endpoint; el rol se valida en servidor.
        u.setRol(datos.rol() == null ? Rol.CLIENTE : datos.rol());
        u.setHabilitado(true);
        return vista(usuarios.save(u));
    }

    @PatchMapping("/{id}/estado")
    @Operation(summary="Cambiar estado de usuario", description="Habilita o deshabilita una cuenta sin borrar su historial.")
    @Transactional
    public UsuarioVista cambiarEstado(@PathVariable Long id, @Valid @RequestBody CambiarEstado datos, Authentication autenticacion) {
        Usuario u = usuarios.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        Usuario actor = (Usuario) autenticacion.getPrincipal();
        if (!datos.habilitado()) {
            if (u.getId().equals(actor.getId())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "No puedes deshabilitar tu propia cuenta");
            }
            if (u.getRol() == Rol.ADMIN && usuarios.findAll().stream()
                    .noneMatch(x -> !x.getId().equals(id) && x.getRol() == Rol.ADMIN && x.isHabilitado())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Debe permanecer al menos un administrador activo");
            }
        }
        u.setHabilitado(datos.habilitado());
        return vista(usuarios.save(u));
    }

    public record ActualizarUsuario(
        @NotBlank String nombre,
        @NotBlank String apellidos,
        @NotBlank @Email String correo,
        @Size(min = 12, max = 128) String password,
        Rol rol,
        Boolean habilitado
    ) {}

    @PutMapping("/{id}")
    @Operation(summary="Actualizar usuario", description="Actualiza datos de perfil, rol, estado y opcionalmente contraseña.")
    @Transactional
    public UsuarioVista actualizar(@PathVariable Long id, @Valid @RequestBody ActualizarUsuario datos, Authentication autenticacion) {
        Usuario u = usuarios.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        String correo = datos.correo().strip().toLowerCase(Locale.ROOT);
        usuarios.findByCorreo(correo).filter(otro -> !otro.getId().equals(id)).ifPresent(otro -> {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está asociado a otro usuario");
        });
        u.setNombre(datos.nombre().strip()); u.setApellidos(datos.apellidos().strip()); u.setCorreo(correo);
        if (datos.password() != null && !datos.password().isBlank()) u.setPasswordHash(encoder.encode(datos.password()));
        Usuario actor = (Usuario) autenticacion.getPrincipal();
        boolean quedariaSinAdmin = u.getRol() == Rol.ADMIN
            && (datos.rol() != null && datos.rol() != Rol.ADMIN || Boolean.FALSE.equals(datos.habilitado()))
            && usuarios.findAll().stream().noneMatch(x -> !x.getId().equals(id) && x.getRol() == Rol.ADMIN && x.isHabilitado());
        if (quedariaSinAdmin) throw new ResponseStatusException(HttpStatus.CONFLICT, "Debe permanecer al menos un administrador activo");
        if (Boolean.FALSE.equals(datos.habilitado()) && actor.getId().equals(id))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No puedes deshabilitar tu propia cuenta");
        if (datos.rol() != null) u.setRol(datos.rol());
        if (datos.habilitado() != null) u.setHabilitado(datos.habilitado());
        return vista(usuarios.save(u));
    }

    @DeleteMapping("/{id}")
    @Operation(summary="Eliminar usuario", description="Elimina una cuenta que no tenga órdenes asociadas.")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void eliminar(@PathVariable Long id, Authentication autenticacion) {
        Usuario actor = (Usuario) autenticacion.getPrincipal();
        Usuario objetivo = usuarios.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        if (actor.getId().equals(id)) throw new ResponseStatusException(HttpStatus.CONFLICT, "No puedes eliminar tu propia cuenta");
        if (objetivo.getRol() == Rol.ADMIN && usuarios.findAll().stream().noneMatch(x -> !x.getId().equals(id) && x.getRol() == Rol.ADMIN && x.isHabilitado()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Debe permanecer al menos un administrador activo");
        try { usuarios.delete(objetivo); usuarios.flush(); }
        catch (Exception ex) { throw new ResponseStatusException(HttpStatus.CONFLICT, "No se puede eliminar un usuario que tiene órdenes asociadas; deshabilita su cuenta", ex); }
    }
}
