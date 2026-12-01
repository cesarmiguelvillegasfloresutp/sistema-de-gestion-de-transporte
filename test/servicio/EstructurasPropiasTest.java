package servicio;

import estructuras.ListaDobleTerminal;
import java.util.List;
import modelo.Carreta;
import modelo.Cliente;
import modelo.Planta;
import modelo.Terminal;
import modelo.Tractor;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Pruebas de las estructuras propias tras la auditoría:
 * lista doble de terminales, pilas únicas de deshacer, cola circular de
 * clientes y ordenamientos sobre copias.
 */
public class EstructurasPropiasTest {

    @Test
    public void testListaDobleInsertarNavegarYEliminar() {
        ListaDobleTerminal lista = new ListaDobleTerminal();
        assertTrue(lista.estaVacia());
        assertNull(lista.getActual());
        assertEquals(-1, lista.getPosicionActual());

        lista.insertarAlFinal(new Terminal("20100000001", "A", "x"));
        lista.insertarAlFinal(new Terminal("20100000002", "B", "x"));
        lista.insertarAlFinal(new Terminal("20100000003", "C", "x"));
        assertEquals(3, lista.size());

        assertEquals("20100000003", lista.irUltima().getRuc());
        assertEquals("20100000003", lista.irSiguiente().getRuc());
        assertEquals(2, lista.getPosicionActual());
        assertEquals("20100000002", lista.irAnterior().getRuc());
        assertEquals("20100000001", lista.irPrimera().getRuc());
        assertEquals("20100000001", lista.irAnterior().getRuc());

        // Eliminar el nodo del medio mantiene los enlaces
        lista.eliminar("20100000002");
        assertEquals(2, lista.size());
        assertEquals("20100000003", lista.irSiguiente().getRuc());
        assertEquals("20100000001", lista.irAnterior().getRuc());

        // Eliminar la cabeza actual mueve el puntero al siguiente
        lista.irPrimera();
        lista.eliminar("20100000001");
        assertEquals("20100000003", lista.getActual().getRuc());

        // Eliminar el último y quedar vacía
        lista.eliminar("20100000003");
        assertTrue(lista.estaVacia());
        assertNull(lista.getActual());
        assertNull(lista.eliminar("20100000003"));
    }

    @Test
    public void testTerminalDeshacerEnOrdenLIFO() {
        TerminalServicio s = new TerminalServicio();
        s.guardarTerminal("20100000001", "A", "x");
        s.guardarTerminal("20100000002", "B", "x");
        s.eliminarPorRuc("20100000001");
        s.eliminarPorRuc("20100000002");
        assertEquals(2, s.getCantidadEliminadas());
        assertEquals("20100000002", s.deshacerEliminacion().getRuc());
        assertEquals("20100000001", s.deshacerEliminacion().getRuc());
        assertNull(s.deshacerEliminacion());
        assertEquals(2, s.getTerminales().size());
    }

    @Test
    public void testPlantaDeshacerLIFOConPilaUnica() {
        PlantaServicio s = new PlantaServicio(new java.util.ArrayList<>());
        s.guardarPlanta("20500000001", "A", "x");
        s.guardarPlanta("20500000002", "B", "x");
        s.eliminarPlanta("20500000001");
        s.eliminarPlanta("20500000002");
        assertEquals("20500000002", s.deshacerEliminacion().getRuc());
        assertEquals("20500000001", s.deshacerEliminacion().getRuc());
        assertFalse(s.hayEliminadas());
    }

    @Test
    public void testTractorDeshacerUsaSoloPilaLES() {
        TractorServicio s = new TractorServicio();
        s.registrarTractor("TRA001", 3, "SCANIA", "R450", "TRACTO", 2021, "MTC001");
        s.registrarTractor("TRA002", 3, "VOLVO", "FH", "TRACTO", 2022, "MTC002");
        s.eliminarTractor("TRA001");
        s.eliminarTractor("TRA002");
        assertEquals(2, s.getCantidadEliminados());
        assertEquals(2, s.getPilaTractorLES().size());
        assertEquals("TRA002", s.deshacerEliminacion().getPlaca());
        assertEquals(1, s.getCantidadEliminados());
        assertEquals("TRA001", s.deshacerEliminacion().getPlaca());
        assertFalse(s.hayEliminados());
        assertNull(s.deshacerEliminacion());
    }

    @Test
    public void testColaClientesCircularYLimite() {
        ClienteServicio s = new ClienteServicio();
        for (int i = 0; i < ClienteServicio.CAPACIDAD_COLA; i++) {
            String ruc = String.format("2000000%04d", i);
            s.guardarCliente(ruc, "C" + i, "x");
            s.pedirAtencion(ruc);
        }
        assertTrue(s.colaLlena());
        s.guardarCliente("20999999999", "Extra", "x");
        try {
            s.pedirAtencion("20999999999");
            fail("Debe rechazar con la cola llena");
        } catch (IllegalStateException esperado) {
            // correcto
        }
        // Liberar un lugar y reutilizarlo (vuelta circular)
        assertEquals("20000000000", s.atenderSiguiente().getRuc());
        s.pedirAtencion("20999999999");
        List<Cliente> enCola = s.obtenerCola();
        assertEquals(ClienteServicio.CAPACIDAD_COLA, enCola.size());
        assertEquals("20000000001", enCola.get(0).getRuc());
        assertEquals("20999999999", enCola.get(enCola.size() - 1).getRuc());
        assertEquals("20000000001", s.proximoEnCola().getRuc());
    }

    @Test
    public void testOrdenamientosNoModificanLaOriginal() {
        TractorServicio t = new TractorServicio();
        t.registrarTractor("ZZZ999", 3, "A", "M", "C", 2020, "MTC1");
        t.registrarTractor("AAA111", 5, "B", "M", "C", 2021, "MTC2");
        assertEquals("AAA111", t.ordenarTractorsPorPlaca().get(0).getPlaca());
        assertEquals("AAA111", t.ordenarTractorsPorEjes().get(0).getPlaca());
        assertEquals("ZZZ999", t.getTractors().get(0).getPlaca());

        PlantaServicio p = new PlantaServicio(new java.util.ArrayList<>());
        p.guardarPlanta("20500000009", "Zeta", "x");
        p.guardarPlanta("20500000001", "Alfa", "x");
        assertEquals("ALFA", p.ordenarPlantaPorNombre().get(0).getNombre());
        assertEquals("20500000001", p.ordenarPlantaPorRuc().get(0).getRuc());
        assertEquals("ZETA", p.getPlantas().get(0).getNombre());
    }

    @Test
    public void testCarretaSeleccionPorMarcaYAnio() {
        CarretaServicio s = new CarretaServicio();
        s.guardarCarreta("AAA111", 3, "Volvo", "M", "C", 2019, "MTC00001");
        s.guardarCarreta("BBB222", 3, "Alfa", "M", "C", 2022, "MTC00002");
        s.guardarCarreta("CCC333", 3, "Zeta", "M", "C", 2020, "MTC00003");
        List<Carreta> porMarca = s.ordenarCarretaPorMarca();
        assertEquals("ALFA", porMarca.get(0).getMarca());
        assertEquals("ZETA", porMarca.get(2).getMarca());
        List<Carreta> porAnio = s.ordenarCarretaPorAnio();
        assertEquals(2022, porAnio.get(0).getAnio());
        assertEquals(2019, porAnio.get(2).getAnio());
        List<Carreta> porPlaca = s.ordenarCarretaPorPlaca();
        assertEquals("AAA111", porPlaca.get(0).getPlaca());
        assertEquals(3, s.cantidad());
    }

    @Test
    public void testGestorEquiposEliminar() {
        GestorEquipos.getTractores().clear();
        Tractor t = new Tractor("DEL123", 3, "V", "M", "C", 2020, "MTC12345");
        GestorEquipos.agregarTractor(t);
        assertTrue(GestorEquipos.eliminarTractor("del123"));
        assertFalse(GestorEquipos.eliminarTractor("DEL123"));
        assertTrue(GestorEquipos.getTractores().isEmpty());
    }

    @Test
    public void testGestorLogisticaIdRutaYEliminar() {
        Planta p = new Planta("20500000077", "P", "x");
        GestorLogistica.agregarPlanta(p);
        assertTrue(GestorLogistica.eliminarPlanta("20500000077"));
        assertFalse(GestorLogistica.eliminarPlanta("20500000077"));
        assertTrue(GestorLogistica.generarIdRuta() >= 1);
    }
}
