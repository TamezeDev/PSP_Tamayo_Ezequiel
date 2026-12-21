package actividad2_tcp;

import java.net.Socket;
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
    }


}
