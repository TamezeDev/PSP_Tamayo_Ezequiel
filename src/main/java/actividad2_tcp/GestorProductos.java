package actividad2_tcp;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class GestorProductos {
    private final Map<Integer, Producto> productos;
    private final String rutaFichero;

    public GestorProductos(String rutaFichero) {
        this.rutaFichero = rutaFichero;
        this.productos = new HashMap<>();
        cargarDatos();
    }


    private void cargarDatos() {
        Path fichero = Path.of(rutaFichero);
        if (!Files.exists(fichero)){
            System.out.println("[INFO] - No existe " + rutaFichero + ". Se inicia sin productos.");
            return;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(fichero.toFile()))){
            Object productosObjeto = ois.readObject();
            if (productosObjeto instanceof Map<?,?> mapLeido){
                productos.clear();
                for (Map.Entry<?,?> entry : mapLeido.entrySet()){
                    if (entry.getKey() instanceof  Integer id && entry.getValue() instanceof Producto producto) productos.put(id, producto);
                }
            }
        }catch (IOException | ClassNotFoundException e){
            System.out.println("[ERROR] - No se pudo leer el fichero de datos ");
        }
    }

    private void guardarDatos() {
        Path fichero = Path.of(rutaFichero);
        Path padre = fichero.getParent();
        try {
            if (Files.exists(padre)) Files.createDirectory(padre);
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fichero.toFile()))) {
                oos.writeObject(productos);
            } catch (IOException e) {
                System.out.println("[ERROR] - No se pudo guardar datos en el fichero");
            }
        } catch (IOException e) {
            System.out.println("[ERROR] - No se pudo crear directorio padre");
        }
    }
}
