# PSP – Actividad de Evaluación Continua (2.º DAM)

Proyecto Java con Maven y Lombok desarrollado para el módulo de **Programación de Servicios y Procesos**, dividido en dos prácticas de concurrencia y comunicaciones en red.

**Autor:** Ezequiel Tamayo

## Estructura del proyecto

```text
PSP_Tamayo_Ezequiel/
├── pom.xml
├── productos.dat
└── src/
    └── main/
        └── java/
            ├── actividad1_fabrica/
            │   ├── AlmacenTelas.java
            │   ├── AlmacenCamisetas.java
            │   ├── Suministrador.java
            │   ├── Costurero.java
            │   ├── Cliente.java
            │   └── MainFabrica.java
            └── actividad2_tcp/
                ├── Producto.java
                ├── FicheroProducto.java
                ├── GuardadoEnFicheroException.java
                ├── GestorProductos.java
                ├── Servidor.java
                ├── ClienteHandler.java
                └── Cliente.java
```

## Actividad 1 – Programación multihilo (`actividad1_fabrica`)

Simulación concurrente de una fábrica de camisetas sin variables `static`, sincronizada mediante monitores explícitos (`synchronized`, `while` + `wait()` y `notifyAll()`):

* **Almacenes compartidos:** `AlmacenTelas` (máximo 20 rollos, retirada atómica de 2 rollos por camiseta) y `AlmacenCamisetas` (máximo 10 camisetas).
* **Hilos (`Runnable`):**
    * 2 × `Suministrador`: depositan 20 rollos cada uno (100–300 ms).
    * 2 × `Costurero`: confeccionan 10 camisetas cada uno (200–400 ms).
    * 2 × `Cliente`: retiran 10 camisetas cada uno (300–600 ms).
* **Cierre limpio:** balance exacto (40 rollos → 20 camisetas → 20 compras) y espera final en `MainFabrica` mediante `join()`, dejando ambos almacenes a `0`.

**Ejecución:** lanzar `actividad1_fabrica.MainFabrica`.

## Actividad 2 – Aplicación cliente-servidor con Sockets TCP (`actividad2_tcp`)

Gestión distribuida de un catálogo de productos con persistencia en fichero binario y atención simultánea a múltiples clientes:

* **Modelo y persistencia:** `Producto` (`Serializable`, `serialVersionUID = 1L` y anotaciones de Lombok), `FicheroProducto` (lectura/escritura con `ObjectInputStream`/`ObjectOutputStream` en `productos.dat`) y `GuardadoEnFicheroException`.
* **Lógica sincronizada:** `GestorProductos` utiliza un `HashMap<Integer, Producto>` compartido con métodos `synchronized`, validaciones de negocio y *rollback* en memoria si falla la escritura en disco.
* **Servidor concurrente:** `Servidor` escucha en el puerto `5000`, gestiona las conexiones mediante un *pool* fijo de 10 hilos (`ExecutorService`) y controla el total y los clientes activos con `AtomicInteger`.
* **Protocolo TCP:** texto en UTF-8 separado por `|` (`PrintWriter` con *autoFlush*) con los comandos `LISTAR`, `BUSCAR_ID`, `BUSCAR_CAT`, `AÑADIR`, `ACTUALIZAR_STOCK`, `ELIMINAR` y `SALIR`.
* **Cliente de consola:** `Cliente` se conecta a `localhost:5000` y ofrece un menú interactivo de 7 opciones con validación de entradas y gestión de errores de conexión.

**Ejecución:**
1. Iniciar `actividad2_tcp.Servidor`.
2. Ejecutar una o varias instancias de `actividad2_tcp.Cliente` *(en IntelliJ: activar **Allow multiple instances** en la configuración de ejecución para probar clientes simultáneos)*.

## Requisitos

* Proyecto Maven con dependencia **Lombok** (habilitar *Annotation Processing* en el IDE si no está activo).
