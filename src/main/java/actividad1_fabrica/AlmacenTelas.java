package actividad1_fabrica;

import lombok.Getter;

@Getter
public class AlmacenTelas {
    private int rollos;
    private final int capacidadMaxima;

    public AlmacenTelas(int capacidadMaxima) {
        this.capacidadMaxima = capacidadMaxima;
        this.rollos = 0;
    }

    // Métodos sincronizados para garantizar un único acceso simultaneo
    public synchronized void depositar(String nombreHilo) throws InterruptedException {
        while (rollos == capacidadMaxima) {
            System.out.println(String.format("$s esperando: almacén de telas lleno (%d/%d)", nombreHilo, rollos, capacidadMaxima));
            wait();
        }
        rollos++;
        System.out.println(String.format("%s deposita rollo de tela -> Rollos en almacén: %d", nombreHilo, rollos));
        notifyAll();
    }

    public synchronized void retirar(String nombreHilo) throws InterruptedException {
        while (rollos < 2) {
            System.out.println(String.format("%s esperando: No quedan suficiente rollos en el almacén (%d/2 necesarios)", nombreHilo, rollos));
            wait();
        }
        rollos -= 2;
        System.out.println(String.format("%s retira 2 rollos de tela -> Rollos en almacén: %d", nombreHilo, rollos));
        notifyAll();
    }
}
