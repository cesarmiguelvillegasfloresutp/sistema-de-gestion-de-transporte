/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package servicio;

import estructuras.ListaDobleTerminal;
import estructuras.PilaTerminalLES;
import java.util.ArrayList;
import java.util.List;
import modelo.Terminal;

/**
 * Servicio de gestión de Terminales.
 * Evidencia el uso de:
 * - Lista enlazada doble propia (ListaDobleTerminal) con puntero de navegación bidireccional: primera, anterior, siguiente, última.
 * - Pila enlazada (PilaTerminalLES) para almacenar el historial de terminales eliminadas y permitir deshacer (LIFO).
 *
 * @author cesar, yimmy
 */
public class TerminalServicio {

    private final ListaDobleTerminal terminales = new ListaDobleTerminal();

    private final PilaTerminalLES eliminadas = new PilaTerminalLES();

    public TerminalServicio() {
    }

    public TerminalServicio(List<Terminal> listaInicial) {
        if (listaInicial != null) {
            for (Terminal t : listaInicial) {
                guardarTerminal(t.getRuc(), t.getNombre(), t.getDireccion());
            }
        }
    }

    public List<Terminal> getTerminales() {
        return terminales.getElementos();
    }

    public Terminal obtenerPorRuc(String ruc) {
        return terminales.buscar(ruc);
    }

    public boolean buscarTerminalPorRuc(String ruc) {
        return obtenerPorRuc(ruc) != null;
    }

    public boolean guardarTerminal(String ruc, String nombre, String direccion) {
        if (ruc == null || nombre == null || direccion == null) {
            return false;
        }
        if (buscarTerminalPorRuc(ruc.trim())) {
            return false;
        }
        terminales.insertarAlFinal(new Terminal(ruc.trim(), nombre.trim(), direccion.trim()));
        return true;
    }

    public boolean editarPorRuc(String ruc, String nombre, String direccion) {
        Terminal t = obtenerPorRuc(ruc);
        if (t == null) {
            return false;
        }
        t.setNombre(nombre.trim());
        t.setDireccion(direccion.trim());
        return true;
    }

    public boolean modificarTerminal(String ruc, String nombre, String direccion) {
        return editarPorRuc(ruc, nombre, direccion);
    }

    public boolean eliminarPorRuc(String ruc) {
        Terminal t = terminales.eliminar(ruc);
        if (t == null) {
            return false;
        }
        eliminadas.push(t);
        return true;
    }

    public Terminal deshacerEliminacion() {
        if (eliminadas.isEmpty()) {
            return null;
        }
        Terminal t = eliminadas.pop();
        if (buscarTerminalPorRuc(t.getRuc())) {
            return null;
        }
        terminales.insertarAlFinal(t);
        return t;
    }

    public boolean hayEliminadas() {
        return !eliminadas.isEmpty();
    }

    public int getCantidadEliminadas() {
        return eliminadas.size();
    }

    // Navegación interactiva de la Lista Enlazada Doble (LED)
    public Terminal getTerminalActual() {
        return terminales.getActual();
    }

    public int getPosicionActual() {
        return terminales.getPosicionActual();
    }

    public Terminal irPrimera() {
        return terminales.irPrimera();
    }

    public Terminal irUltima() {
        return terminales.irUltima();
    }

    public Terminal irSiguiente() {
        return terminales.irSiguiente();
    }

    public Terminal irAnterior() {
        return terminales.irAnterior();
    }

    public List<Terminal> buscarPorNombre(String texto) {
        List<Terminal> resultado = new ArrayList<>();
        if (texto == null || texto.isBlank()) {
            return resultado;
        }
        String buscado = texto.toLowerCase().trim();
        List<Terminal> todas = terminales.getElementos();
        for (int i = 0; i < todas.size(); i++) {
            if (todas.get(i).getNombre().toLowerCase().contains(buscado)) {
                resultado.add(todas.get(i));
            }
        }
        return resultado;
    }
}
