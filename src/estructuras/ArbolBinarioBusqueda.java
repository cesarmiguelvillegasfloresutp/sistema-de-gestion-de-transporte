package estructuras;

import java.util.ArrayList;

/**
 * Árbol Binario de Búsqueda (ABB) con clave entera, según la guía del curso:
 * insertar y buscar recursivos, y recorridos PreOrden / InOrden / PostOrden.
 * Los recorridos devuelven una lista para poder mostrarlos en las vistas.
 */
public class ArbolBinarioBusqueda<T> {

    public static class Node<T> {
        private Node<T> lchild;
        private Node<T> rchild;
        private int key;
        private T value;

        public Node(int key, T value) {
            this.lchild = null;
            this.rchild = null;
            this.key = key;
            this.value = value;
        }

        public Node<T> getLchild() { return lchild; }
        public void setLchild(Node<T> lchild) { this.lchild = lchild; }
        public Node<T> getRchild() { return rchild; }
        public void setRchild(Node<T> rchild) { this.rchild = rchild; }
        public int getKey() { return key; }
        public T getValue() { return value; }
    }

    private Node<T> root;
    private int size;

    public ArbolBinarioBusqueda() {
        root = null;
        size = 0;
    }

    public boolean estaVacio() {
        return root == null;
    }

    public int size() {
        return size;
    }

    public void limpiar() {
        root = null;
        size = 0;
    }

    // Inserción recursiva (claves repetidas se ignoran, como en el curso)
    public void insertar(int key, T value) {
        root = insertar(root, key, value);
    }

    private Node<T> insertar(Node<T> nodo, int key, T value) {
        if (nodo == null) {
            size++;
            return new Node<>(key, value);
        }
        if (key < nodo.getKey()) {
            nodo.setLchild(insertar(nodo.getLchild(), key, value));
        } else if (key > nodo.getKey()) {
            nodo.setRchild(insertar(nodo.getRchild(), key, value));
        }
        return nodo;
    }

    // Búsqueda recursiva por clave: devuelve el valor o null
    public T buscar(int key) {
        Node<T> n = buscar(root, key);
        return n == null ? null : n.getValue();
    }

    private Node<T> buscar(Node<T> nodo, int key) {
        if (nodo == null || nodo.getKey() == key) {
            return nodo;
        }
        if (key < nodo.getKey()) {
            return buscar(nodo.getLchild(), key);
        }
        return buscar(nodo.getRchild(), key);
    }

    public ArrayList<T> preOrden() {
        ArrayList<T> res = new ArrayList<>();
        preOrden(root, res);
        return res;
    }

    private void preOrden(Node<T> nodo, ArrayList<T> res) {
        if (nodo != null) {
            res.add(nodo.getValue());
            preOrden(nodo.getLchild(), res);
            preOrden(nodo.getRchild(), res);
        }
    }

    // InOrden: devuelve los elementos ordenados por clave ascendente
    public ArrayList<T> inOrden() {
        ArrayList<T> res = new ArrayList<>();
        inOrden(root, res);
        return res;
    }

    private void inOrden(Node<T> nodo, ArrayList<T> res) {
        if (nodo != null) {
            inOrden(nodo.getLchild(), res);
            res.add(nodo.getValue());
            inOrden(nodo.getRchild(), res);
        }
    }

    public ArrayList<T> postOrden() {
        ArrayList<T> res = new ArrayList<>();
        postOrden(root, res);
        return res;
    }

    private void postOrden(Node<T> nodo, ArrayList<T> res) {
        if (nodo != null) {
            postOrden(nodo.getLchild(), res);
            postOrden(nodo.getRchild(), res);
            res.add(nodo.getValue());
        }
    }
}
