package cl.duoc.homemaster;

import cl.duoc.homemaster.usuario.Rol;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RolesTest {
    @Test
    void sistemaContemplaLosTresRolesSolicitados() {
        assertArrayEquals(new Rol[]{Rol.CLIENTE, Rol.VENDEDOR, Rol.ADMIN}, Rol.values());
    }
}
