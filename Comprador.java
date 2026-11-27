import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;

public class Comprador extends Thread {

    private String nombre;
    private VentaEntradas venta;

    // [MODIFICADO] Renombrado/separado para controlar límite de 4 y posesión actual
    private int totalAdquiridas;     // Máximo 4 en toda la simulación (no baja al devolver)
    private int entradasConservadas; // Las que tiene actualmente (sube y baja)

    // [AUMENTADO] Cantidades configuradas desde Main
    private int comprasFase1;
    private int devolucionesFase2;
    private int comprasFase3;

    // [AUMENTADO] Barrera para sincronizar el fin de cada fase con Main
    private CyclicBarrier barrera;
    private final StringBuilder[] mensajesPorFase = {
        new StringBuilder(),
        new StringBuilder(),
        new StringBuilder()
    };

    // [MODIFICADO] Constructor recibe las cantidades de cada fase y la barrera
    public Comprador(String nombre, VentaEntradas venta,
                     int comprasFase1, int devolucionesFase2, int comprasFase3,
                     CyclicBarrier barrera) {
        super(nombre);
        this.nombre = nombre;
        this.venta = venta;
        this.comprasFase1 = comprasFase1;
        this.devolucionesFase2 = devolucionesFase2;
        this.comprasFase3 = comprasFase3;
        this.barrera = barrera;
        this.totalAdquiridas = 0;
        this.entradasConservadas = 0;
    }

    // Constructor simple usado por la prueba automatizada.
    public Comprador(String nombre, VentaEntradas venta) {
        this(nombre, venta, 1, 0, 0, null);
    }

    @Override
    public void run() {
        try {
            // ================= FASE 1: COMPRAS INICIALES =================
            ejecutarCompras(comprasFase1, 0);
            if (barrera != null) {
                barrera.await(); // Espera a que todos terminen Fase 1
            }

            // ================= FASE 2: CANCELACIONES =====================
            ejecutarDevoluciones(devolucionesFase2);
            if (barrera != null) {
                barrera.await(); // Espera a que todos terminen Fase 2
            }

            // ================= FASE 3: SEGUNDA COMPRA ====================
            ejecutarCompras(comprasFase3, 2);
            if (barrera != null) {
                barrera.await(); // Espera a que todos terminen Fase 3
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (BrokenBarrierException e) {
            System.out.println("Error de sincronización en " + nombre);
        }

        if (barrera == null) {
            System.out.println(nombre + " finalizó. Total adquiridas: "
                    + totalAdquiridas + " | Conservadas: " + entradasConservadas);
        }
    }

    // [AUMENTADO] Lógica de compra respetando el límite máximo de 4
    private void ejecutarCompras(int cantidad, int fase) throws InterruptedException {
        for (int i = 0; i < cantidad; i++) {
            if (totalAdquiridas >= 4) {
                registrarMensaje(fase, nombre + " alcanzó el límite máximo de 4 entradas.");
                break;
            }

            if (venta.comprarEntrada()) {
                totalAdquiridas++;
                entradasConservadas++;
                registrarMensaje(fase, nombre + " compró una entrada (Total adquiridas: "
                        + totalAdquiridas + ")");
            } else {
                registrarMensaje(fase, nombre + " no pudo comprar (sin stock).");
            }
            Thread.sleep(100);
        }
    }

    // [AUMENTADO] Lógica de devolución impidiendo devolver más de las conservadas
    private void ejecutarDevoluciones(int cantidad) throws InterruptedException {
        for (int i = 0; i < cantidad; i++) {
            if (entradasConservadas <= 0) {
                registrarMensaje(1, nombre + " no tiene entradas para devolver.");
                break;
            }

            if (venta.cancelarCompra()) {
                entradasConservadas--;
                registrarMensaje(1, nombre + " devolvió una entrada (Conservadas: "
                        + entradasConservadas + ")");
            }
            Thread.sleep(100);
        }
    }

    private void registrarMensaje(int fase, String mensaje) {
        if (barrera == null) {
            System.out.println(mensaje);
        } else {
            mensajesPorFase[fase].append(mensaje).append(System.lineSeparator());
        }
    }

    public void imprimirMensajesFase(int fase) {
        System.out.print(mensajesPorFase[fase]);
    }

    // [AUMENTADO] Getters para verificaciones en Main
    public int getTotalAdquiridas() {
        return totalAdquiridas;
    }

    public int getEntradasConservadas() {
        return entradasConservadas;
    }

    public int getComprasExitosas() {
        return totalAdquiridas;
    }
}