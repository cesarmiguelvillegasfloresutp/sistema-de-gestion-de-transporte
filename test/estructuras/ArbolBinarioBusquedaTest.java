package estructuras;

import java.util.ArrayList;
import static org.junit.Assert.*;
import org.junit.Test;

public class ArbolBinarioBusquedaTest {

    private ArbolBinarioBusqueda<String> arbolCurso() {
        ArbolBinarioBusqueda<String> a = new ArbolBinarioBusqueda<>();
        int[] claves = {50, 20, 60, 10, 25, 55, 80};
        String[] valores = {"A", "B", "C", "D", "E", "F", "G"};
        for (int i = 0; i < claves.length; i++) {
            a.insertar(claves[i], valores[i]);
        }
        return a;
    }

    @Test
    public void recorridosDelEjercicioDelCurso() {
        ArbolBinarioBusqueda<String> a = arbolCurso();
        assertEquals("[A, B, D, E, C, F, G]", a.preOrden().toString());
        assertEquals("[D, B, E, A, F, C, G]", a.inOrden().toString());
        assertEquals("[D, E, B, F, G, C, A]", a.postOrden().toString());
        assertEquals(7, a.size());
    }

    @Test
    public void buscarYDuplicados() {
        ArbolBinarioBusqueda<String> a = arbolCurso();
        assertEquals("F", a.buscar(55));
        assertNull(a.buscar(99));
        a.insertar(50, "X");
        assertEquals("A", a.buscar(50));
        assertEquals(7, a.size());
    }

    @Test
    public void arbolVacio() {
        ArbolBinarioBusqueda<String> a = new ArbolBinarioBusqueda<>();
        assertTrue(a.estaVacio());
        assertNull(a.buscar(1));
        assertEquals(new ArrayList<String>(), a.inOrden());
    }
}
