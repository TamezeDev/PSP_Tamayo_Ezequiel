package actividad2_tcp;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ConnectException;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class Cliente {
    private static final String HOST = "localhost";
    private static final int PUERTO = 5000;

    public static void main(String[] args) {
        try (Socket socket = new Socket(HOST, PUERTO);
             BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter salida = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
             Scanner teclado = new Scanner(System.in, StandardCharsets.UTF_8)) {

            System.out.println("Conectado al servidor (" + HOST + ":" + PUERTO + ").");
            boolean continuar = true;

            while (continuar) {
                mostrarMenu();
                String opcion = teclado.nextLine().trim();

                switch (opcion) {
                    case "1" -> {
                        salida.println("LISTAR");
                        mostrarRespuestaLista(entrada);
                    }
                    case "2" -> {
                        Integer id = leerEntero(teclado, "Introduce el ID del producto: ");
                        if (id == null) break;
                        salida.println("BUSCAR_ID|" + id);
                        mostrarRespuestaSimple(entrada);
                    }
                    case "3" -> {
                        String categoria = leerTextoSinSeparador(teclado, "Introduce la categoría: ");
                        salida.println("BUSCAR_CAT|" + categoria);
                        mostrarRespuestaLista(entrada);
                    }
                    case "4" -> {
                        Integer id = leerEntero(teclado, "ID del nuevo producto: ");
                        if (id == null) break;
                        String nombre = leerTextoSinSeparador(teclado, "Nombre: ");
                        String categoria = leerTextoSinSeparador(teclado, "Categoría: ");
                        Double precio = leerDouble(teclado, "Precio: ");
                        if (precio == null) break;
                        Integer stock = leerEntero(teclado, "Stock inicial: ");
                        if (stock == null) break;

                        salida.println("AÑADIR|" + id + "|" + nombre + "|" + categoria + "|" + precio + "|" + stock);
                        mostrarRespuestaSimple(entrada);
                    }
                    case "5" -> {
                        Integer id = leerEntero(teclado, "ID del producto a actualizar: ");
                        if (id == null) break;
                        Integer nuevoStock = leerEntero(teclado, "Nuevo stock: ");
                        if (nuevoStock == null) break;

                        salida.println("ACTUALIZAR_STOCK|" + id + "|" + nuevoStock);
                        mostrarRespuestaSimple(entrada);
                    }
                    case "6" -> {
                        Integer id = leerEntero(teclado, "ID del producto a eliminar: ");
                        if (id == null) break;

                        salida.println("ELIMINAR|" + id);
                        mostrarRespuestaSimple(entrada);
                    }
                    case "7" -> {
                        salida.println("SALIR");
                        mostrarRespuestaSimple(entrada);
                        continuar = false;
                    }
                    default -> System.out.println("[AVISO] Opción no válida. Elige un número del 1 al 7.");
                }
            }
        } catch (ConnectException e) {
            System.out.println("[ERROR] No se pudo conectar al servidor en " + HOST + ":" + PUERTO);
            System.out.println("Comprueba que el servidor esté iniciado.");
        } catch (IOException e) {
            System.out.println("[ERROR] Se perdió la conexión con el servidor: " + e.getMessage());
        }
    }

    private static void mostrarRespuestaSimple(BufferedReader entrada) throws IOException {
        String respuesta = entrada.readLine();
        if (respuesta == null) {
            throw new IOException("El servidor cerró la conexión de forma inesperada.");
        }
        System.out.println(respuesta);
    }

    private static void mostrarRespuestaLista(BufferedReader entrada) throws IOException {
        String respuesta = entrada.readLine();
        if (respuesta == null) {
            throw new IOException("El servidor cerró la conexión de forma inesperada.");
        }
        if (respuesta.startsWith("[ERROR]") || !respuesta.equals("Mostrando listado")) {
            System.out.println(respuesta);
            return;
        }

        System.out.println(respuesta);
        int contador = 0;
        String linea;
        while ((linea = entrada.readLine()) != null && !linea.equals("Fin del listado")) {
            System.out.println("  " + linea);
            contador++;
        }
        if (linea == null) {
            throw new IOException("El servidor cerró la conexión antes de terminar el listado.");
        }
        if (contador == 0) {
            System.out.println("  (No se encontraron productos.)");
        } else {
            System.out.println(linea);
        }
    }

    private static Integer leerEntero(Scanner teclado, String mensaje) {
        System.out.print(mensaje);
        String texto = teclado.nextLine().trim();
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            System.out.println("[ERROR] Debes introducir un número entero válido.");
            return null;
        }
    }

    private static Double leerDouble(Scanner teclado, String mensaje) {
        System.out.print(mensaje);
        String texto = teclado.nextLine().trim().replace(",", ".");
        try {
            return Double.parseDouble(texto);
        } catch (NumberFormatException e) {
            System.out.println("[ERROR] Debes introducir un precio numérico válido.");
            return null;
        }
    }

    private static String leerTextoSinSeparador(Scanner teclado, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String texto = teclado.nextLine();
            if (texto.contains("|")) {
                System.out.println("[ERROR] El texto no puede contener el carácter '|'.");
            } else {
                return texto;
            }
        }
    }

    private static void mostrarMenu() {
        System.out.println("\n===== Gestión de catálogo de servidor TCP =====");
        System.out.println("1. Listar todos los productos");
        System.out.println("2. Buscar producto por ID");
        System.out.println("3. Buscar productos por categoría");
        System.out.println("4. Añadir un nuevo producto");
        System.out.println("5. Actualizar el stock de un producto");
        System.out.println("6. Eliminar un producto por ID");
        System.out.println("7. Salir");
        System.out.print("Selecciona una opción: ");
    }
}
