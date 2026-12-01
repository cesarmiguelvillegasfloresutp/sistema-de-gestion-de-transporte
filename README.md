# Sistema de Gestión de Transporte

Aplicación de escritorio (Java 21, Swing, proyecto NetBeans/Ant) para gestionar una operación de transporte de contenedores: tractores, carretas, contenedores, clientes, plantas, terminales, rutas, unidades, viajes y cochera.

## Requisitos
- JDK 21
- NetBeans (el proyecto usa `AbsoluteLayout` del GUI Builder, incluido en NetBeans)

## Ejecución
1. Abrir el proyecto en NetBeans y ejecutar **Run Project** (clase principal `main.Main`), o compilar con *Clean and Build*.
2. Se abre el login. Usuario de acceso: `carlos.quispe@transporte.pe` / `clave1000` (también se pueden registrar usuarios nuevos).
3. Los datos se cargan desde `data/*.csv` al iniciar y se guardan al cerrar la ventana principal o al cerrar sesión.

## Estructura
- `src/main` – punto de entrada (`Main`).
- `src/vista` – ventanas y paneles Swing (`.java` + `.form`, editables en el GUI Builder).
- `src/servicio` – lógica de negocio y gestores.
- `src/modelo` – entidades.
- `src/estructuras` – estructuras de datos propias (pilas, colas, lista doble, ABB).
- `src/datos` – capa de lectura/escritura CSV.
- `data` – archivos CSV con los datos del sistema.
- `test` – pruebas JUnit 4.
