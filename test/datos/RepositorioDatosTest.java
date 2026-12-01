package datos;

import java.io.File;
import java.nio.file.Files;
import java.util.List;
import static org.junit.Assert.*;
import org.junit.Test;
import servicio.GestorEquipos;
import servicio.GestorLogistica;
import servicio.GestorViajes;
import servicio.Sesion;

public class RepositorioDatosTest {

    @Test
    public void csvLeerEscribirYSaneo() throws Exception {
        File tmp = Files.createTempFile("csv", ".csv").toFile();
        tmp.deleteOnExit();
        List<String[]> filas = new java.util.ArrayList<>();
        filas.add(new String[]{"a", "b,c", "d"});
        CsvArchivo.escribir(tmp.getPath(), "x,y,z", filas);
        List<String[]> leidas = CsvArchivo.leer(tmp.getPath());
        assertEquals(1, leidas.size());
        assertEquals("b;c", leidas.get(0)[1]);
        assertTrue(CsvArchivo.leer("no/existe.csv").isEmpty());
    }

    @Test
    public void carpetaInexistenteSeCreaAlGuardarYNoRompeLaLectura() throws Exception {
        File base = Files.createTempDirectory("vacio").toFile();
        File sub = new File(base, "nueva/data");
        RepositorioDatos.setDirectorio(sub.getPath());
        try {
            RepositorioDatos.cargarTodo(); // no existe nada: no debe lanzar excepción
            RepositorioDatos.guardarUsuarios();
            assertTrue(new File(sub, "usuarios.csv").exists());
        } finally {
            RepositorioDatos.setDirectorio("data");
        }
    }

    @Test
    public void cargaYRoundTripDeLosCsvDeEjemplo() throws Exception {
        RepositorioDatos.setDirectorio("data");
        RepositorioDatos.cargarTodo();
        assertTrue(Sesion.getUsuarioServicio().getUsuarios().size() >= 20);
        assertTrue(GestorLogistica.getClientes().size() >= 20);
        assertTrue(GestorLogistica.getPlantas().size() >= 20);
        assertTrue(GestorLogistica.getTerminales().size() >= 20);
        assertTrue(GestorLogistica.getRutas().size() >= 20);
        assertTrue(GestorEquipos.getTractores().size() >= 20);
        assertTrue(GestorEquipos.getCarretas().size() >= 20);
        assertTrue(GestorEquipos.getContenedores().size() >= 20);
        assertTrue(GestorEquipos.getUnidades().size() >= 7);
        assertTrue(GestorViajes.getViajes().size() >= 20);
        assertNotNull(GestorViajes.buscarPorId(20));
        assertNotNull(Sesion.getUsuarioServicio().autenticar("carlos.quispe@transporte.pe", "clave1000"));

        // Los gestores son estáticos: otros tests pueden haber añadido datos, por eso se usa >=
        File tmp = Files.createTempDirectory("datos").toFile();
        RepositorioDatos.setDirectorio(tmp.getPath());
        RepositorioDatos.guardarTodo();
        assertTrue(Files.readAllLines(new File(tmp, "viajes.csv").toPath()).size() >= 21);
        assertTrue(Files.readAllLines(new File(tmp, "unidades.csv").toPath()).size() >= 8);
        RepositorioDatos.setDirectorio("data");
    }
}
