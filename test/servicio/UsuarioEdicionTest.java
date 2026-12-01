package servicio;

import modelo.Direccion;
import modelo.Usuario;
import static org.junit.Assert.*;
import org.junit.Test;

public class UsuarioEdicionTest {

    private UsuarioServicio servicio() {
        UsuarioServicio s = new UsuarioServicio();
        s.guardarUsuario("11111111", "ANA PEREZ", new Direccion(1, "ATE", "LIMA", "LIMA", "AV 1"),
                "ana@mail.com", "clave1");
        s.guardarUsuario("22222222", "LUIS RAMOS", new Direccion(1, "ATE", "LIMA", "LIMA", "AV 2"),
                "luis@mail.com", "clave2");
        return s;
    }

    private Direccion dir() {
        return new Direccion(1, "CALLAO", "CALLAO", "LIMA", "AV NUEVA 5");
    }

    @Test
    public void editaDatosSinCambiarDniNiClave() {
        UsuarioServicio s = servicio();
        s.actualizarUsuario("11111111", "ANA GOMEZ", dir(), "ana.g@mail.com", null, null);
        Usuario u = s.obtenerUsuarioPorDni("11111111");
        assertEquals("ANA GOMEZ", u.getNombre());
        assertEquals("ana.g@mail.com", u.getCorreo());
        assertEquals("CALLAO", u.getDireccionCochera().getDistrito());
        assertEquals("clave1", u.getContrasenia());
        assertEquals("11111111", u.getDni());
    }

    @Test(expected = IllegalArgumentException.class)
    public void correoDuplicadoDeOtroUsuario() {
        servicio().actualizarUsuario("11111111", "ANA", dir(), "luis@mail.com", null, null);
    }

    @Test
    public void mantenerSuPropioCorreoEsValido() {
        UsuarioServicio s = servicio();
        s.actualizarUsuario("11111111", "ANA", dir(), "ana@mail.com", null, null);
        assertEquals("ANA", s.obtenerUsuarioPorDni("11111111").getNombre());
    }

    @Test(expected = IllegalArgumentException.class)
    public void cambioDeClaveExigeLaActual() {
        servicio().actualizarUsuario("11111111", "ANA", dir(), "ana@mail.com", "mala", "nueva123");
    }

    @Test
    public void cambioDeClaveCorrecto() {
        UsuarioServicio s = servicio();
        s.actualizarUsuario("11111111", "ANA", dir(), "ana@mail.com", "clave1", "nueva123");
        assertNotNull(s.autenticar("ana@mail.com", "nueva123"));
        assertNull(s.autenticar("ana@mail.com", "clave1"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void claveNuevaMuyCorta() {
        servicio().actualizarUsuario("11111111", "ANA", dir(), "ana@mail.com", "clave1", "abc");
    }
}
