package actividad1_fabrica;

import java.util.Random;

public class Cliente implements Runnable {
    private final String nombre;
    private final AlmacenCamisetas almacenCamisetas;
    private final int totalCamisetas;
    private final Random random;

    public Cliente(AlmacenCamisetas camisetas, int totalCamisetas) {
        this.almacenCamisetas = camisetas;
        this.totalCamisetas = totalCamisetas;
        nombre = Thread.currentThread().getName();
        random = new Random();
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < totalCamisetas; i++) {
                int tiempoEspera = random.nextInt(300, 600 + 1);
                Thread.sleep(tiempoEspera);
                almacenCamisetas.retirar(nombre);
            }
            System.out.println(String.format("$s ha finalizado. $d camisetas retiradas", nombre, totalCamisetas));
        } catch (InterruptedException e) {
            System.out.println("Hilo " + nombre + " fue interrumpido");
            Thread.currentThread().interrupt();
        }
    }
}
