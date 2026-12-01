package datos;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Lectura y escritura de archivos CSV (separador coma, UTF-8, primera línea = cabecera).
 * Los campos no pueden contener comas ni saltos de línea: se sustituyen al escribir.
 */
public class CsvArchivo {

    public static final String SEPARADOR = ",";

    // Lee todas las filas de datos (omite la cabecera y las líneas vacías)
    public static List<String[]> leer(String ruta) throws IOException {
        List<String[]> filas = new ArrayList<>();
        File archivo = new File(ruta);
        if (!archivo.exists()) {
            return filas;
        }
        try (BufferedReader br = new BufferedReader(
                new FileReader(archivo, java.nio.charset.StandardCharsets.UTF_8))) {
            String linea = br.readLine(); // cabecera
            while ((linea = br.readLine()) != null) {
                if (!linea.isBlank()) {
                    String[] campos = linea.split(SEPARADOR, -1);
                    for (int i = 0; i < campos.length; i++) {
                        campos[i] = campos[i].trim();
                    }
                    filas.add(campos);
                }
            }
        }
        return filas;
    }

    public static void escribir(String ruta, String cabecera, List<String[]> filas) throws IOException {
        File archivo = new File(ruta);
        File carpeta = archivo.getParentFile();
        if (carpeta != null && !carpeta.exists()) {
            carpeta.mkdirs();
        }
        try (BufferedWriter bw = new BufferedWriter(
                new FileWriter(archivo, java.nio.charset.StandardCharsets.UTF_8))) {
            bw.write(cabecera);
            bw.newLine();
            for (String[] fila : filas) {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < fila.length; i++) {
                    if (i > 0) {
                        sb.append(SEPARADOR);
                    }
                    sb.append(limpiar(fila[i]));
                }
                bw.write(sb.toString());
                bw.newLine();
            }
        }
    }

    private static String limpiar(String campo) {
        if (campo == null) {
            return "";
        }
        return campo.replace(',', ';').replace('\n', ' ').replace('\r', ' ');
    }
}
