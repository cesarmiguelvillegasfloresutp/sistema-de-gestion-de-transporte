package servicio;

import modelo.Usuario;

/**
 * Sesión de la aplicación: comparte el UsuarioServicio entre el login y el
 * resto de vistas, y recuerda el usuario que ingresó.
 */
public class Sesion {

    private static final UsuarioServicio usuarioServicio = new UsuarioServicio();
    private static Usuario usuarioActual;

    public static UsuarioServicio getUsuarioServicio() {
        return usuarioServicio;
    }

    public static void iniciar(Usuario usuario) {
        usuarioActual = usuario;
    }

    public static void cerrar() {
        usuarioActual = null;
    }

    public static Usuario getUsuario() {
        return usuarioActual;
    }

    public static boolean haySesion() {
        return usuarioActual != null;
    }
}
