package actividad1_fabrica;

import lombok.Getter;

@Getter
public class AlmacenCamisetas {
    private int camisetas;
    private final int capacidadMaxima;

    public AlmacenCamisetas(int capacidadMaxima) {
        this.capacidadMaxima = capacidadMaxima;
        this.camisetas = 0;
    }

    // Métodos sincronizados para garantizar un único acceso simultaneo
    public synchronized void depositar(String nombreHilo) throws InterruptedException {
        while (camisetas == capacidadMaxima) {
            System.out.println(String.format("%s esperando: almacén de camisetas lleno (%d/%d)", nombreHilo, camisetas, capacidadMaxima));
            wait();
        }
        camisetas++;
        System.out.println(String.format("%s hace camiseta -> Camisetas en almacén: %d", nombreHilo, camisetas));
        notifyAll();
    }

    public synchronized void retirar(String nombreHilo) throws InterruptedException {
        while (camisetas <= 0) {
            System.out.println(String.format("%s esperando: No queda ninguna camiseta en el almacén", nombreHilo));
            wait();
        }
        camisetas--;
        System.out.println(String.format("%s retira camiseta -> Camisetas en almacén: %d", nombreHilo, camisetas));
        notifyAll();
    }
}
