package actividad2_tcp;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Producto implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String nombre;
    private String categoria;
    private double precio;
    private int stock;

    @Override
    public String toString() {
        return String.format("ID: %d | Nombre: %s | Categoría: %s | Precio: %.2f € | Stock: %d unidades.",
                id, nombre, categoria, precio, stock);
    }
}
