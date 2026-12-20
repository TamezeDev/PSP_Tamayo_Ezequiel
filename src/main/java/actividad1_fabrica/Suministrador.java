package actividad1_fabrica;


import java.util.Random;

public class Suministrador implements Runnable {
    private final String nombre;
    private final AlmacenTelas almacenTelas;
    private final int totalRollos;
    private final Random random;

    public Suministrador(AlmacenTelas almacenTelas, int totalRollos) {
        this.almacenTelas = almacenTelas;
        this.totalRollos = totalRollos;
        nombre = Thread.currentThread().getName();
        random = new Random();
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < totalRollos; i++) {
                int tiempoDescanso = random.nextInt(100, 300 + 1);
                Thread.sleep(tiempoDescanso);
                almacenTelas.depositar(nombre);
            }
            System.out.println(String.format("$s ha finalizado. $d rollos de tela depositados", nombre, totalRollos));
        } catch (InterruptedException e) {
            System.out.println("Hilo " + nombre + " fue interrumpido");
            Thread.currentThread().interrupt();
        }
    }
}
