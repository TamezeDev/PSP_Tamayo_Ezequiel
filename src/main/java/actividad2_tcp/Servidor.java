package actividad2_tcp;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class Servidor {
    private static final int PUERTO = 5000;
    private static final String RUTA_FICHERO = "productos.dat";

    public static void main(String[] args) {
        GestorProductos gestorProductos = new GestorProductos(RUTA_FICHERO);
        ExecutorService pool = Executors.newFixedThreadPool(10); // limitado a 10 hilos simultáneos

        AtomicInteger totalClientes = new AtomicInteger(0);
        AtomicInteger clientesActivos = new AtomicInteger(0);

        System.out.println("Servidor iniciado en el puerto " + PUERTO);
        System.out.println("Esperando conexiones de clientes...");

        try (ServerSocket servidor = new ServerSocket(PUERTO)) {
            while (true) {
                Socket cliente = servidor.accept();
                int idCliente = totalClientes.incrementAndGet();
                int activos = clientesActivos.incrementAndGet();
                String nombreCliente = "Cliente-" + idCliente;
                System.out.printf("[CONEXIÓN] - %s conectado desde %s:%d (Activos: %d)%n",
                        nombreCliente,
                        cliente.getInetAddress().getHostAddress(),
                        cliente.getPort(),
                        activos
                );
                pool.execute(new ClienteHandler(cliente, gestorProductos, nombreCliente, clientesActivos));
            }
        } catch (
                IOException e) {
            System.out.println("[ERROR] - Fallo en el servidor TCP: " + e.getMessage());
        } finally {
            pool.shutdown();
        }
    }
}
