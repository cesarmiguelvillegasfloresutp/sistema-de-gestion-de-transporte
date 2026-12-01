package datos;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import modelo.Carreta;
import modelo.Cliente;
import modelo.Contenedor;
import modelo.Direccion;
import modelo.Planta;
import modelo.Ruta;
import modelo.Terminal;
import modelo.Tractor;
import modelo.Ubicacion;
import modelo.UnidadTransporte;
import modelo.Usuario;
import modelo.Viaje;
import servicio.GestorEquipos;
import servicio.GestorLogistica;
import servicio.GestorViajes;
import servicio.Sesion;

/**
 * Capa de datos: carga y guarda en archivos CSV el estado de los gestores
 * (equipos, logística, viajes) y de los usuarios.
 * Las filas inválidas (el modelo lanza IllegalArgumentException) se omiten con un aviso.
 */
public class RepositorioDatos {

    private static String directorio = resolverDirectorio();

    // Usa ./data si existe; si no, la carpeta data junto al jar (o a las clases) de la aplicación
    private static String resolverDirectorio() {
        java.io.File local = new java.io.File("data");
        if (local.isDirectory()) {
            return local.getPath();
        }
        try {
            java.io.File origen = new java.io.File(RepositorioDatos.class
                    .getProtectionDomain().getCodeSource().getLocation().toURI());
            java.io.File base = origen.isFile() ? origen.getParentFile() : origen;
            for (int i = 0; i < 3 && base != null; i++, base = base.getParentFile()) {
                java.io.File candidata = new java.io.File(base, "data");
                if (candidata.isDirectory()) {
                    return candidata.getPath();
                }
            }
        } catch (java.net.URISyntaxException | SecurityException | NullPointerException ex) {
            System.err.println("[CSV] No se pudo ubicar la carpeta junto a la aplicación: " + ex.getMessage());
        }
        return local.getPath();
    }

    private static final String CAB_USUARIOS = "dni,nombre,correo,contrasenia,distrito,provincia,departamento,direccion";
    private static final String CAB_RUC = "ruc,nombre,direccion";
    private static final String CAB_PLANTAS = "ruc,nombre,direccion,programacion";
    private static final String CAB_EJES = "placa,ejes,marca,modelo,carroceria,anio,mtc";
    private static final String CAB_CONTENEDORES = "codigo,payload,tara";
    private static final String CAB_RUTAS = "id,cochera_id,distrito,provincia,departamento,direccion,ruc_retiro,ruc_planta,ruc_final,tarifa";
    private static final String CAB_UNIDADES = "placa_tractor,placa_carreta,prioridad";
    private static final String CAB_VIAJES = "id,codigo_contenedor,placa_tractor,ruc_planta,ruc_terminal,ruc_cliente,id_ruta";

    public static void setDirectorio(String nuevo) {
        directorio = nuevo;
    }

    public static String getDirectorio() {
        return directorio;
    }

    private static String ruta(String nombre) {
        return directorio + "/" + nombre + ".csv";
    }

    private static List<String[]> leer(String nombre) {
        try {
            return CsvArchivo.leer(ruta(nombre));
        } catch (IOException ex) {
            System.err.println("No se pudo leer " + ruta(nombre) + ": " + ex.getMessage());
            return new ArrayList<>();
        }
    }

    private static void escribir(String nombre, String cabecera, List<String[]> filas) {
        try {
            CsvArchivo.escribir(ruta(nombre), cabecera, filas);
        } catch (IOException ex) {
            System.err.println("No se pudo escribir " + ruta(nombre) + ": " + ex.getMessage());
        }
    }

    private static void omitida(String archivo, int numero, Exception ex) {
        System.err.println("[CSV] " + archivo + " fila " + numero + " omitida: " + ex.getMessage());
    }

    // ---------------------------------------------------------------- CARGA

    public static void cargarTodo() {
        cargarUsuarios();
        cargarClientes();
        cargarPlantas();
        cargarTerminales();
        cargarTractores();
        cargarCarretas();
        cargarContenedores();
        cargarRutas();
        cargarUnidades();
        cargarViajes();
    }

    private static void cargarUsuarios() {
        List<Usuario> usuarios = Sesion.getUsuarioServicio().getUsuarios();
        int n = 1;
        for (String[] f : leer("usuarios")) {
            try {
                Direccion dir = new Direccion(1, f[4], f[5], f[6], f[7]);
                if (!Sesion.getUsuarioServicio().existeDni(f[0])
                        && !Sesion.getUsuarioServicio().existeCorreo(f[2])) {
                    usuarios.add(new Usuario(f[0], f[1], dir, f[2], f[3]));
                }
            } catch (RuntimeException ex) {
                omitida("usuarios", n, ex);
            }
            n++;
        }
    }

    private static void cargarClientes() {
        int n = 1;
        for (String[] f : leer("clientes")) {
            try {
                if (GestorLogistica.buscarClientePorRuc(f[0]) == null) {
                    GestorLogistica.agregarCliente(new Cliente(f[0], f[1], f[2]));
                }
            } catch (RuntimeException ex) {
                omitida("clientes", n, ex);
            }
            n++;
        }
    }

    private static void cargarPlantas() {
        int n = 1;
        for (String[] f : leer("plantas")) {
            try {
                if (GestorLogistica.buscarPlantaPorRuc(f[0]) == null) {
                    Planta p = new Planta(f[0], f[1], f[2]);
                    String[] valores = f[3].split(";");
                    if (valores.length == Planta.DIAS * Planta.TURNOS) {
                        for (int d = 0; d < Planta.DIAS; d++) {
                            for (int t = 0; t < Planta.TURNOS; t++) {
                                p.setCarga(d, t, Integer.parseInt(valores[d * Planta.TURNOS + t].trim()));
                            }
                        }
                    }
                    GestorLogistica.agregarPlanta(p);
                }
            } catch (RuntimeException ex) {
                omitida("plantas", n, ex);
            }
            n++;
        }
    }

    private static void cargarTerminales() {
        int n = 1;
        for (String[] f : leer("terminales")) {
            try {
                if (GestorLogistica.buscarTerminalPorRuc(f[0]) == null) {
                    GestorLogistica.agregarTerminal(new Terminal(f[0], f[1], f[2]));
                }
            } catch (RuntimeException ex) {
                omitida("terminales", n, ex);
            }
            n++;
        }
    }

    private static void cargarTractores() {
        int n = 1;
        for (String[] f : leer("tractores")) {
            try {
                if (buscarTractor(f[0]) == null) {
                    GestorEquipos.agregarTractor(new Tractor(f[0], Integer.parseInt(f[1]), f[2], f[3],
                            f[4], Integer.parseInt(f[5]), f[6]));
                }
            } catch (RuntimeException ex) {
                omitida("tractores", n, ex);
            }
            n++;
        }
    }

    private static void cargarCarretas() {
        int n = 1;
        for (String[] f : leer("carretas")) {
            try {
                if (buscarCarreta(f[0]) == null) {
                    GestorEquipos.agregarCarreta(new Carreta(f[0], Integer.parseInt(f[1]), f[2], f[3],
                            f[4], Integer.parseInt(f[5]), f[6]));
                }
            } catch (RuntimeException ex) {
                omitida("carretas", n, ex);
            }
            n++;
        }
    }

    private static void cargarContenedores() {
        int n = 1;
        for (String[] f : leer("contenedores")) {
            try {
                if (buscarContenedor(f[0]) == null) {
                    GestorEquipos.agregarContenedor(new Contenedor(f[0],
                            Double.parseDouble(f[1]), Double.parseDouble(f[2])));
                }
            } catch (RuntimeException ex) {
                omitida("contenedores", n, ex);
            }
            n++;
        }
    }

    private static void cargarRutas() {
        int n = 1;
        for (String[] f : leer("rutas")) {
            try {
                int id = Integer.parseInt(f[0]);
                if (GestorLogistica.buscarRutaPorId(id) == null) {
                    Ubicacion cochera = new Ubicacion(Integer.parseInt(f[1]), f[2], f[3], f[4], f[5]);
                    GestorLogistica.agregarRuta(new Ruta(id, cochera,
                            GestorLogistica.buscarTerminalPorRuc(f[6]),
                            GestorLogistica.buscarPlantaPorRuc(f[7]),
                            GestorLogistica.buscarTerminalPorRuc(f[8]),
                            Double.parseDouble(f[9])));
                }
            } catch (RuntimeException ex) {
                omitida("rutas", n, ex);
            }
            n++;
        }
    }

    private static void cargarUnidades() {
        int n = 1;
        for (String[] f : leer("unidades")) {
            try {
                Tractor t = buscarTractor(f[0]);
                Carreta c = f[1].isEmpty() ? null : buscarCarreta(f[1]);
                if (t == null) {
                    throw new IllegalArgumentException("tractor inexistente: " + f[0]);
                }
                GestorEquipos.agregarUnidad(new UnidadTransporte(t, c, Integer.parseInt(f[2])));
            } catch (RuntimeException ex) {
                omitida("unidades", n, ex);
            }
            n++;
        }
    }

    private static void cargarViajes() {
        int n = 1;
        for (String[] f : leer("viajes")) {
            try {
                int id = Integer.parseInt(f[0]);
                if (GestorViajes.buscarPorId(id) == null) {
                    GestorViajes.agregarViaje(new Viaje(id,
                            buscarContenedor(f[1]),
                            GestorEquipos.buscarUnidadPorTractor(f[2]),
                            GestorLogistica.buscarPlantaPorRuc(f[3]),
                            GestorLogistica.buscarTerminalPorRuc(f[4]),
                            GestorLogistica.buscarClientePorRuc(f[5]),
                            GestorLogistica.buscarRutaPorId(Integer.parseInt(f[6]))));
                }
            } catch (RuntimeException ex) {
                omitida("viajes", n, ex);
            }
            n++;
        }
    }

    private static Tractor buscarTractor(String placa) {
        for (Tractor t : GestorEquipos.getTractores()) {
            if (t.getPlaca().equalsIgnoreCase(placa)) {
                return t;
            }
        }
        return null;
    }

    private static Carreta buscarCarreta(String placa) {
        for (Carreta c : GestorEquipos.getCarretas()) {
            if (c.getPlaca().equalsIgnoreCase(placa)) {
                return c;
            }
        }
        return null;
    }

    private static Contenedor buscarContenedor(String codigo) {
        for (Contenedor c : GestorEquipos.getContenedores()) {
            if (c.getCodigo().equalsIgnoreCase(codigo)) {
                return c;
            }
        }
        return null;
    }

    // -------------------------------------------------------------- GUARDADO

    public static void guardarTodo() {
        guardarUsuarios();

        List<String[]> filas = new ArrayList<>();
        for (Cliente c : GestorLogistica.getClientes()) {
            filas.add(new String[]{c.getRuc(), c.getNombre(), c.getDireccion()});
        }
        escribir("clientes", CAB_RUC, filas);

        filas = new ArrayList<>();
        for (Planta p : GestorLogistica.getPlantas()) {
            StringBuilder prog = new StringBuilder();
            for (int d = 0; d < Planta.DIAS; d++) {
                for (int t = 0; t < Planta.TURNOS; t++) {
                    if (prog.length() > 0) {
                        prog.append(';');
                    }
                    prog.append(p.getCarga(d, t));
                }
            }
            filas.add(new String[]{p.getRuc(), p.getNombre(), p.getDireccion(), prog.toString()});
        }
        escribir("plantas", CAB_PLANTAS, filas);

        filas = new ArrayList<>();
        for (Terminal t : GestorLogistica.getTerminales()) {
            filas.add(new String[]{t.getRuc(), t.getNombre(), t.getDireccion()});
        }
        escribir("terminales", CAB_RUC, filas);

        filas = new ArrayList<>();
        for (Tractor t : GestorEquipos.getTractores()) {
            filas.add(new String[]{t.getPlaca(), String.valueOf(t.getEjes()), t.getMarca(), t.getModelo(),
                t.getCarroceria(), String.valueOf(t.getAnio()), t.getMTC()});
        }
        escribir("tractores", CAB_EJES, filas);

        filas = new ArrayList<>();
        for (Carreta c : GestorEquipos.getCarretas()) {
            filas.add(new String[]{c.getPlaca(), String.valueOf(c.getEjes()), c.getMarca(), c.getModelo(),
                c.getCarroceria(), String.valueOf(c.getAnio()), c.getMTC()});
        }
        escribir("carretas", CAB_EJES, filas);

        filas = new ArrayList<>();
        for (Contenedor c : GestorEquipos.getContenedores()) {
            filas.add(new String[]{c.getCodigo(), String.valueOf(c.getPayload()), String.valueOf(c.getTara())});
        }
        escribir("contenedores", CAB_CONTENEDORES, filas);

        filas = new ArrayList<>();
        for (Ruta r : GestorLogistica.getRutasOrdenadasPorId()) {
            Ubicacion u = r.getCochera();
            filas.add(new String[]{String.valueOf(r.getId()),
                u == null ? "0" : String.valueOf(u.getId()),
                u == null ? "" : u.getDistrito(), u == null ? "" : u.getProvincia(),
                u == null ? "" : u.getDepartamento(), u == null ? "" : u.getDireccion(),
                r.getTerminalRetiro() == null ? "" : r.getTerminalRetiro().getRuc(),
                r.getPlantaCarga() == null ? "" : r.getPlantaCarga().getRuc(),
                r.getTerminalFinal() == null ? "" : r.getTerminalFinal().getRuc(),
                String.valueOf(r.getTarifa())});
        }
        escribir("rutas", CAB_RUTAS, filas);

        filas = new ArrayList<>();
        for (UnidadTransporte u : GestorEquipos.getUnidades()) {
            filas.add(new String[]{u.getTractor().getPlaca(),
                u.getCarreta() == null ? "" : u.getCarreta().getPlaca(),
                String.valueOf(u.getPrioridadCochera())});
        }
        escribir("unidades", CAB_UNIDADES, filas);

        filas = new ArrayList<>();
        for (Viaje v : GestorViajes.getViajesOrdenadosPorId()) {
            filas.add(new String[]{String.valueOf(v.getId()),
                v.getContenedor() == null ? "" : v.getContenedor().getCodigo(),
                v.getUnidad() == null ? "" : v.getUnidad().getPlaca(),
                v.getPlanta() == null ? "" : v.getPlanta().getRuc(),
                v.getTerminal() == null ? "" : v.getTerminal().getRuc(),
                v.getCliente() == null ? "" : v.getCliente().getRuc(),
                v.getRuta() == null ? "0" : String.valueOf(v.getRuta().getId())});
        }
        escribir("viajes", CAB_VIAJES, filas);
    }

    public static void guardarUsuarios() {
        List<String[]> filas = new ArrayList<>();
        for (Usuario u : Sesion.getUsuarioServicio().getUsuarios()) {
            Direccion d = u.getDireccionCochera();
            filas.add(new String[]{u.getDni(), u.getNombre(), u.getCorreo(), u.getContrasenia(),
                d == null ? "" : d.getDistrito(), d == null ? "" : d.getProvincia(),
                d == null ? "" : d.getDepartamento(), d == null ? "" : d.getDireccion()});
        }
        escribir("usuarios", CAB_USUARIOS, filas);
    }
}
