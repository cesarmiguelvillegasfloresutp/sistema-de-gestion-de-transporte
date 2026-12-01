/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package estructuras;

import java.util.ArrayList;
import java.util.List;
import modelo.Terminal;

/**
 * Lista enlazada doble dedicada a la entidad Terminal.
 * Cada nodo tiene enlaces "anterior" y "siguiente"; la lista guarda
 * cabeza (primero), cola (último), longitud y un puntero "actual" de navegación.
 * Todo autocontenido en esta clase con un nodo estático interno.
 *
 * @author cesar
 */
public class ListaDobleTerminal {

    private static class NodoTerminal {
        private final Terminal dato;
        private NodoTerminal anterior;
        private NodoTerminal siguiente;

        public NodoTerminal(Terminal dato) {
            this.dato = dato;
            this.anterior = null;
            this.siguiente = null;
        }
    }

    private NodoTerminal cabeza;
    private NodoTerminal cola;
    private NodoTerminal actual;
    private int longitud;

    public ListaDobleTerminal() {
        this.cabeza = null;
        this.cola = null;
        this.actual = null;
        this.longitud = 0;
    }

    public boolean estaVacia() {
        return cabeza == null;
    }

    public int size() {
        return longitud;
    }

    public void insertarAlFinal(Terminal t) {
        if (t == null) {
            return;
        }
        NodoTerminal nuevo = new NodoTerminal(t);
        if (cabeza == null) {
            cabeza = nuevo;
            cola = nuevo;
            actual = nuevo;
        } else {
            nuevo.anterior = cola;
            cola.siguiente = nuevo;
            cola = nuevo;
        }
        longitud++;
    }

    private NodoTerminal buscarNodo(String ruc) {
        NodoTerminal aux = cabeza;
        while (aux != null) {
            if (aux.dato.getRuc().equals(ruc)) {
                return aux;
            }
            aux = aux.siguiente;
        }
        return null;
    }

    public Terminal buscar(String ruc) {
        NodoTerminal nodo = buscarNodo(ruc);
        return (nodo != null) ? nodo.dato : null;
    }

    /**
     * Elimina el nodo con el RUC indicado. Si era el nodo actual, el puntero
     * pasa al siguiente (o al anterior si era el último).
     */
    public Terminal eliminar(String ruc) {
        NodoTerminal nodo = buscarNodo(ruc);
        if (nodo == null) {
            return null;
        }
        if (nodo.anterior == null) {
            cabeza = nodo.siguiente;
        } else {
            nodo.anterior.siguiente = nodo.siguiente;
        }
        if (nodo.siguiente == null) {
            cola = nodo.anterior;
        } else {
            nodo.siguiente.anterior = nodo.anterior;
        }
        if (actual == nodo) {
            actual = (nodo.siguiente != null) ? nodo.siguiente : nodo.anterior;
        }
        longitud--;
        return nodo.dato;
    }

    public Terminal getActual() {
        return (actual != null) ? actual.dato : null;
    }

    /**
     * Posición (base 0) del nodo actual, o -1 si la lista está vacía.
     */
    public int getPosicionActual() {
        int indice = 0;
        NodoTerminal aux = cabeza;
        while (aux != null) {
            if (aux == actual) {
                return indice;
            }
            aux = aux.siguiente;
            indice++;
        }
        return -1;
    }

    public Terminal irPrimera() {
        actual = cabeza;
        return getActual();
    }

    public Terminal irUltima() {
        actual = cola;
        return getActual();
    }

    public Terminal irSiguiente() {
        if (actual != null && actual.siguiente != null) {
            actual = actual.siguiente;
        }
        return getActual();
    }

    public Terminal irAnterior() {
        if (actual != null && actual.anterior != null) {
            actual = actual.anterior;
        }
        return getActual();
    }

    /**
     * Recorre desde la cabeza hacia la cola.
     */
    public List<Terminal> getElementos() {
        List<Terminal> lista = new ArrayList<>();
        NodoTerminal aux = cabeza;
        while (aux != null) {
            lista.add(aux.dato);
            aux = aux.siguiente;
        }
        return lista;
    }
}
