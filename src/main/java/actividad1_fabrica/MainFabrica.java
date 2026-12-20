package actividad1_fabrica;

import java.util.List;

public class MainFabrica {
    public static void main(String[] args) {
        int capacidadMaxTelas = 20;
        int capacidadMaxCamisetas = 10;

        AlmacenTelas almacenTelas = new AlmacenTelas(capacidadMaxTelas);
        AlmacenCamisetas almacenCamisetas = new AlmacenCamisetas(capacidadMaxCamisetas);

        System.out.println("Inicio de la fábrica de camisetas");
        List<Thread> threads = obtenerHilosTrabajadores(almacenCamisetas, almacenTelas);
        // Ejecución de hilos
        for (Thread thread : threads) {
            thread.start();
        }
        // Espera final de trabajo
        try {
            for (Thread thread : threads) {
                thread.join();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("El hilo principal fue interrumpido mientras esperaba.");
        }
        System.out.println("Programa finalizado");
        System.out.println("Rollos  de tela finales en almacén: " + almacenTelas.getRollos());
        System.out.println("Camisetas finales en almacén: " + almacenCamisetas.getCamisetas());
    }

    private static List<Thread> obtenerHilosTrabajadores(
            AlmacenCamisetas almacenCamisetas, AlmacenTelas almacenTelas) {
        // Consumo
        int rolloPorSuministrador = 20;
        int camisetaPorCosturero = 10;
        int camisetaPorCliente = 10;

        return List.of(
                new Thread(new Suministrador(almacenTelas, rolloPorSuministrador, "Suministrador 1")),
                new Thread(new Suministrador(almacenTelas, rolloPorSuministrador, "Suministrador 2")),
                new Thread(new Costurero(almacenTelas, almacenCamisetas, camisetaPorCosturero, "Costurero 1")),
                new Thread(new Costurero(almacenTelas, almacenCamisetas, camisetaPorCosturero, "Costurero 2")),
                new Thread(new Cliente(almacenCamisetas, camisetaPorCliente, "Cliente 1")),
                new Thread(new Cliente(almacenCamisetas, camisetaPorCliente, "Cliente 2")));
    }
}