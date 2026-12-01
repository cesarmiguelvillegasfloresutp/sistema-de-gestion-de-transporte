package servicio;

import estructuras.ArbolBinarioBusqueda;
import java.util.ArrayList;
import modelo.Cliente;
import modelo.Planta;
import modelo.Terminal;
import modelo.Ruta;

public class GestorLogistica {

    private static ArrayList<Cliente> clientes = new ArrayList<>();
    private static ArrayList<Planta> plantas = new ArrayList<>();
    private static ArrayList<Terminal> terminales = new ArrayList<>();
    private static ArrayList<Ruta> rutas = new ArrayList<>();

    public static void agregarCliente(Cliente cliente) {
        clientes.add(cliente);
    }

    public static ArrayList<Cliente> getClientes() {
        return clientes;
    }

    public static Cliente buscarClientePorRuc(String ruc) {
        if (ruc == null) return null;
        for (Cliente c : clientes) {
            if (c.getRuc().equalsIgnoreCase(ruc.trim())) {
                return c;
            }
        }
        return null;
    }

    public static boolean eliminarCliente(String ruc) {
        if (ruc == null) return false;
        for (int i = 0; i < clientes.size(); i++) {
            Cliente c = clientes.get(i);
            if (c.getRuc().equalsIgnoreCase(ruc.trim())) {
                clientes.remove(i);
                return true;
            }
        }
        return false;
    }
    
    public static void agregarPlanta(Planta planta) {
        plantas.add(planta);
    }

    public static ArrayList<Planta> getPlantas() {
        return plantas;
    }

    public static Planta buscarPlantaPorRuc(String ruc) {
        if (ruc == null) return null;
        for (Planta p : plantas) {
            if (p.getRuc().equalsIgnoreCase(ruc.trim())) {
                return p;
            }
        }
        return null;
    }

    public static boolean eliminarPlanta(String ruc) {
        if (ruc == null) return false;
        for (int i = 0; i < plantas.size(); i++) {
            Planta p = plantas.get(i);
            if (p.getRuc().equalsIgnoreCase(ruc.trim())) {
                plantas.remove(i);
                return true;
            }
        }
        return false;
    }
    
    public static void agregarTerminal(Terminal terminal) {
        terminales.add(terminal);
    }

    public static ArrayList<Terminal> getTerminales() {
        return terminales;
    }

    public static Terminal buscarTerminalPorRuc(String ruc) {
        if (ruc == null) return null;
        for (Terminal t : terminales) {
            if (t.getRuc().equalsIgnoreCase(ruc.trim())) {
                return t;
            }
        }
        return null;
    }

    public static boolean eliminarTerminal(String ruc) {
        if (ruc == null) return false;
        for (int i = 0; i < terminales.size(); i++) {
            Terminal t = terminales.get(i);
            if (t.getRuc().equalsIgnoreCase(ruc.trim())) {
                terminales.remove(i);
                return true;
            }
        }
        return false;
    }

    
    // ABB: índice de rutas por id
    private static ArbolBinarioBusqueda<Ruta> indiceRutas = new ArbolBinarioBusqueda<>();

    private static void reconstruirIndiceRutas() {
        indiceRutas.limpiar();
        for (Ruta r : rutas) {
            indiceRutas.insertar(r.getId(), r);
        }
    }

    // RUTAS ORDENADAS POR ID (RECORRIDO INORDEN DEL ABB)
    public static ArrayList<Ruta> getRutasOrdenadasPorId() {
        reconstruirIndiceRutas();
        return indiceRutas.inOrden();
    }

    public static void agregarRuta(Ruta ruta) {
        rutas.add(ruta);
        indiceRutas.insertar(ruta.getId(), ruta);
    }

    public static boolean eliminarRuta(int id) {
        for (int i = 0; i < rutas.size(); i++) {
            Ruta r = rutas.get(i);
            if (r.getId() == id) {
                rutas.remove(i);
                reconstruirIndiceRutas();
                return true;
            }
        }
        return false;
    }

    public static Ruta buscarRutaPorId(int id) {
        return indiceRutas.buscar(id);
    }

    public static ArrayList<Ruta> getRutas() {
        return rutas;
    }

    public static int generarIdRuta() {
        int mayor = 0;
        for (Ruta r : rutas) {
            if (r.getId() > mayor) {
                mayor = r.getId();
            }
        }
        return mayor + 1;
    }
}
