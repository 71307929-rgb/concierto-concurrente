import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;

public class Main {

    public static void main(String[] args) {

        // [MODIFICADO] Inicia con 6 entradas disponibles
        VentaEntradas venta = new VentaEntradas(6);

        // La acción de la barrera imprime el reporte antes de liberar la fase siguiente.
        String[] nombresFases = {
            "FASE 1 (Compras iniciales)",
            "FASE 2 (Cancelaciones)",
            "FASE 3 (Segunda compra)"
        };
        Comprador[] compradores = new Comprador[3];
        int[] faseActual = {0};
        CyclicBarrier barrera = new CyclicBarrier(4, () -> {
            for (Comprador comprador : compradores) {
                comprador.imprimirMensajesFase(faseActual[0]);
            }
            mostrarEstadoFase(nombresFases[faseActual[0]], venta);
            faseActual[0]++;
        });

        // [MODIFICADO] Configuración exacta de compras y devoluciones antes de iniciar
        // Parámetros: nombre, venta, fase1Compras, fase2Devoluciones, fase3Compras, barrera
        compradores[0] = new Comprador("Comprador 1", venta, 3, 2, 1, barrera);
        compradores[1] = new Comprador("Comprador 2", venta, 2, 1, 1, barrera);
        compradores[2] = new Comprador("Comprador 3", venta, 1, 0, 1, barrera);

        System.out.println("INICIO DE VENTA DE ENTRADAS");

        for (Comprador comprador : compradores) {
            comprador.start();
        }

        try {
            // Esperar a que terminen las tres fases.
            barrera.await();
            barrera.await();
            barrera.await();

            for (Comprador comprador : compradores) {
                comprador.join();
            }

        } catch (InterruptedException | BrokenBarrierException e) {
            Thread.currentThread().interrupt();
            System.out.println("Proceso interrumpido");
            return;
        }

        for (Comprador comprador : compradores) {
            System.out.println(comprador.getName() + " finalizó. Total adquiridas: "
                    + comprador.getTotalAdquiridas() + " | Conservadas: "
                    + comprador.getEntradasConservadas());
        }

        // [MODIFICADO] Resultados finales exigidos en la consigna
        System.out.println("\n================ RESULTADO FINAL ================");
        System.out.println("Compras realizadas: " + venta.getComprasRealizadas() + " entradas.");
        System.out.println("Entradas canceladas: " + venta.getEntradasCanceladas() + " entradas.");
        System.out.println("Entradas vendidas netas: " + venta.getEntradasVendidas() + " entradas.");
        System.out.println("Entradas disponibles: " + venta.getEntradasDisponibles() + ".");

        // Verificación del límite de 4 entradas por comprador
        boolean limiteRespetado = true;
        for (Comprador comprador : compradores) {
            limiteRespetado &= comprador.getTotalAdquiridas() <= 4;
        }
        System.out.println("¿Ningún comprador superó las 4 entradas adquiridas?: " + limiteRespetado);
    }

    // [AUMENTADO] Método auxiliar para imprimir el estado al finalizar cada fase
    private static void mostrarEstadoFase(String nombreFase, VentaEntradas venta) {
        System.out.println("\n--- Fin de " + nombreFase + " ---");
        System.out.println("Stock disponible: " + venta.getEntradasDisponibles());
        System.out.println("Ventas netas: " + venta.getEntradasVendidas());
        System.out.println("-----------------------------------------\n");
    }
}