package actividad2_tcp;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class ClienteHandler implements Runnable {
    private final Socket socket;
    private final GestorProductos gestor;
    private final String nombreCliente;
    private final AtomicInteger clientesActivos;

    public ClienteHandler(Socket socket, GestorProductos gestor, String nombreCliente, AtomicInteger clientesActivos) {
        this.socket = socket;
        this.gestor = gestor;
        this.nombreCliente = nombreCliente;
        this.clientesActivos = clientesActivos;
    }

    @Override
    public void run() {
        try (socket; BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter salida = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true))
        {
            String linea;
            while ((linea = entrada.readLine()) != null) {
                System.out.println(nombreCliente + " - Petición: " + linea);
                if (procesarPeticion(linea, salida)) {
                    break;
                }
            }
        } catch (IOException e) {
            System.out.println("[DESCONEXIÓN] - Error o cierre abrupto de " + nombreCliente + ": " + e.getMessage());
        } finally {
            int restantes = clientesActivos.decrementAndGet();
            System.out.printf("[DESCONEXIÓN] - %s desconectado (Activos: %d)%n", nombreCliente, restantes);
        }
    }

    private boolean procesarPeticion(String linea, PrintWriter salida) {
        String[] partes = linea.split("\\|", -1);
        String comando = partes[0].trim().toUpperCase();

        try {
            switch (comando) {
                case "LISTAR" -> enviarLista(gestor.listarTodos(), salida);
                case "BUSCAR_ID" -> {
                    validarParametros(partes, 2);
                    int id = Integer.parseInt(partes[1].trim());
                    Producto producto = gestor.buscarPorId(id);
                    if (producto == null) {
                        salida.println("[ERROR] - No existe ningún producto con el id " + id);
                    } else {
                        salida.println("PRODUCTO: " + producto);
                    }
                }
                case "BUSCAR_CAT" -> {
                    validarParametros(partes, 2);
                    String categoria = partes[1].trim();
                    if (categoria.isEmpty()) {
                        salida.println("[ERROR] - La categoría no puede estar vacía");
                    } else {
                        enviarLista(gestor.buscarPorCategoria(categoria), salida);
                    }
                }
                case "AÑADIR" -> {
                    validarParametros(partes, 6);
                    int id = Integer.parseInt(partes[1].trim());
                    String nombre = partes[2];
                    String categoria = partes[3];
                    double precio = Double.parseDouble(partes[4].trim().replace(",", "."));
                    int stock = Integer.parseInt(partes[5].trim());

                    Producto nuevoProducto = new Producto(id, nombre, categoria, precio, stock);
                    gestor.aniadirProducto(nuevoProducto);
                    salida.println("Producto añadido correctamente: " + nuevoProducto);
                }
                case "ACTUALIZAR_STOCK" -> {
                    validarParametros(partes, 3);
                    int id = Integer.parseInt(partes[1].trim());
                    int nuevoStock = Integer.parseInt(partes[2].trim());

                    gestor.actualizarStock(id, nuevoStock);
                    salida.println("Stock del producto con id " + id + " actualizado a " + nuevoStock + " unidades");
                }
                case "ELIMINAR" -> {
                    validarParametros(partes, 2);
                    int id = Integer.parseInt(partes[1].trim());
                    gestor.eliminarProducto(id);
                    salida.println("Producto con id " + id + " eliminado correctamente");
                }
                case "SALIR" -> {
                    salida.println("Desconectado del servidor. ¡Vuelve pronto!");
                    return true;
                }
                default -> salida.println("[ERROR] - Comando no reconocido");
            }
        } catch (NumberFormatException e) {
            salida.println("[ERROR] - Formato numérico no válido (revisar id, precio o stock)");
        } catch (IllegalArgumentException | GuardadoEnFicheroException e) {
            salida.println("[ERROR] - " + e.getMessage());
        }
        return false;
    }

    private void validarParametros(String[] partes, int esperados) {
        if (partes.length != esperados) {
            throw new IllegalArgumentException("Número de parámetros enviados incorrecto");
        }
    }

    private void enviarLista(List<Producto> productos, PrintWriter salida) {
        salida.println("Mostrando listado");
        for (Producto producto : productos) {
            salida.println("PRODUCTO: " + producto);
        }
        salida.println("Fin del listado");
    }
}
