package actividad1_fabrica;

import java.util.Random;

public class Costurero implements Runnable {
    private final String nombre;
    private final AlmacenTelas almacenTelas;
    private final AlmacenCamisetas almacenCamisetas;
    private final int totalCamisetas;
    private final Random random;

    public Costurero(AlmacenTelas almacenTelas, AlmacenCamisetas almacenCamisetas, int totalCamisetas) {
        this.almacenTelas = almacenTelas;
        this.almacenCamisetas = almacenCamisetas;
        this.totalCamisetas = totalCamisetas;
        nombre = Thread.currentThread().getName();
        random = new Random();
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < totalCamisetas; i++) {
                almacenTelas.retirar(nombre);
                int tiempoDescanso = random.nextInt(200, 400 + 1);
                Thread.sleep(tiempoDescanso);
                almacenCamisetas.depositar(nombre);
            }
            System.out.println(String.format("$s ha finalizado. $d camisetas hechas", nombre, totalCamisetas));
        } catch (InterruptedException e) {
            System.out.println("Hilo " + nombre + " fue interrumpido");
            Thread.currentThread().interrupt();

        }
    }
}

