package actividad2_tcp;

import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GestorProductos {
    private final Map<Integer, Producto> productos;
    private final FicheroProducto ficheroProducto;

    public GestorProductos(String rutaFichero) {
        this.productos = new HashMap<>();
        this.ficheroProducto = new FicheroProducto(rutaFichero);
        ficheroProducto.cargarDatos(productos);
    }

    public synchronized List<Producto> listarTodos() {
        return new ArrayList<>(productos.values());
    }

    public synchronized Producto buscarPorId(int id) {
        return productos.get(id);
    }

    public synchronized List<Producto> buscarPorCategoria(String categoria) {
        List<Producto> coincidencias = new ArrayList<>();
        if (categoria == null || categoria.isBlank()) return coincidencias;
        for (Producto producto : productos.values()) {
            if (producto.getCategoria() != null && producto.getCategoria().trim().equalsIgnoreCase(categoria.trim())) {
                coincidencias.add(producto);
            }
        }
        return coincidencias;
    }

    public synchronized void aniadirProducto(Producto producto) throws GuardadoEnFicheroException {
        validarProducto(producto);

        producto.setNombre(producto.getNombre().trim());
        producto.setCategoria(producto.getCategoria().trim());
        productos.put(producto.getId(), producto);

        guardarDatos("No se pudo guardar el producto en el fichero", () -> productos.remove(producto.getId()));
    }

    public synchronized void actualizarStock(int id, int nuevoStock) throws GuardadoEnFicheroException {
        if (nuevoStock < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo");
        }
        Producto producto = productos.get(id);
        if (producto == null) {
            throw new IllegalArgumentException("No existe ningún producto con el id " + id);
        }
        int stockAnterior = producto.getStock();
        producto.setStock(nuevoStock);

        guardarDatos("No se pudo guardar el nuevo stock en el fichero", () -> producto.setStock(stockAnterior));
    }

    public synchronized void eliminarProducto(int id) throws GuardadoEnFicheroException {
        Producto eliminado = productos.remove(id);
        if (eliminado == null) {
            throw new IllegalArgumentException("No existe ningún producto con el id " + id);
        }
        guardarDatos("No se pudo guardar la eliminación del producto en el fichero",
                () -> productos.put(eliminado.getId(), eliminado));
    }

    //      ========= MÉTODOS PRIVADOS ===========
    private void guardarDatos(String mensajeError, Runnable operacionDeshacer) throws GuardadoEnFicheroException {
        try {
            ficheroProducto.guardarDatos(productos);
        } catch (IOException e) {
            operacionDeshacer.run();
            System.out.println(e.getMessage());
            throw new GuardadoEnFicheroException(mensajeError);
        }
    }

    private void validarProducto(Producto producto) {
        if (producto == null) {
            throw new IllegalArgumentException("El producto no puede ser nulo.");
        }
        if (producto.getId() <= 0) {
            throw new IllegalArgumentException("El ID debe ser un número entero positivo.");
        }
        if (producto.getNombre() == null || producto.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre del producto no puede estar vacío.");
        }
        if (producto.getCategoria() == null || producto.getCategoria().isBlank()) {
            throw new IllegalArgumentException("La categoría no puede estar vacía.");
        }
        if (producto.getPrecio() <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor que 0.");
        }
        if (producto.getStock() < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo.");
        }
        if (productos.containsKey(producto.getId())) {
            throw new IllegalArgumentException("Ya existe un producto con el ID " + producto.getId() + ".");
        }
    }
}
