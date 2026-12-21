package actividad2_tcp;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public class FicheroProducto {
    private final String rutaFichero;

    public FicheroProducto(String rutaFichero) {
        this.rutaFichero = rutaFichero;
    }

    public void cargarDatos(Map<Integer, Producto> productos) {
        Path fichero = Path.of(rutaFichero);
        if (!Files.exists(fichero)) {
            System.out.println("[INFO] - No existe " + rutaFichero + ". Se inicia sin productos.");
            return;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(fichero.toFile()))) {
            Object productosObjeto = ois.readObject();
            if (productosObjeto instanceof Map<?, ?> mapLeido) {
                productos.clear();
                for (Map.Entry<?, ?> entry : mapLeido.entrySet()) {
                    if (entry.getKey() instanceof Integer id && entry.getValue() instanceof Producto producto)
                        productos.put(id, producto);
                }
            }
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("[ERROR] - No se pudo leer el fichero de datos ");
        }
    }

    public void guardarDatos(Map<Integer, Producto> productos) throws IOException {
        Path fichero = Path.of(rutaFichero);
        Path padre = fichero.getParent();

        if (padre != null && !Files.exists(padre)) {
            try {
                Files.createDirectories(padre);
            } catch (IOException e) {
                throw new IOException("[ERROR] - No se pudo crear el directorio padre: " + e.getMessage(), e);
            }
        }

        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fichero.toFile()))) {
            oos.writeObject(productos);
        } catch (IOException e) {
            throw new IOException("[ERROR] - No se pudo guardar los datos en el fichero: " + e.getMessage(), e);
        }
    }
}
