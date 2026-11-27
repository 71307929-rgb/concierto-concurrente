// Clase que administra las entradas del concierto.
public class VentaEntradas {

    // Cantidad de entradas disponibles.
    private int entradasDisponibles;

    // Cantidad de entradas vendidas.
    private int entradasVendidas;

    private int comprasRealizadas;
    private int entradasCanceladas;


    // Constructor.
    public VentaEntradas(int cantidad) {

        // Evitamos crear un sistema con stock negativo.
        if (cantidad < 0) {
            throw new IllegalArgumentException(
                    "La cantidad no puede ser negativa");
        }

        this.entradasDisponibles = cantidad;
        this.entradasVendidas = 0;
        this.comprasRealizadas = 0;
        this.entradasCanceladas = 0;
    }

    // Método sincronizado para comprar una entrada.
    // Solo un hilo puede ejecutar este método
    // a la vez sobre el mismo objeto VentaEntradas.
    public synchronized boolean comprarEntrada() {

        // Si no hay entradas, la compra no se realiza.
        if (entradasDisponibles == 0) {
            return false;
        }

        // Descontamos una entrada disponible.
        entradasDisponibles--;

        // Registramos una venta exitosa.
        entradasVendidas++;
        comprasRealizadas++;
        return true;
    }
   // [AUMENTADO] Método sincronizado para devolver una entrada
    public synchronized boolean cancelarCompra() {
        if (entradasVendidas == 0) {
            return false;
        }

        entradasDisponibles++;
        entradasVendidas--;
        entradasCanceladas++;

        return true;
    }

    public synchronized int getEntradasDisponibles() {
        return entradasDisponibles;
    }

    public synchronized int getEntradasVendidas() {
        return entradasVendidas;
    }

    // [AUMENTADO] Getters para el reporte final
    public synchronized int getComprasRealizadas() {
        return comprasRealizadas;
    }

    public synchronized int getEntradasCanceladas() {
        return entradasCanceladas;
    }
}
