package co.edu.uniajc.logistics.events;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * Genera la orden de alistamiento. Debe suscribirse con
 * {@code publicador.suscribirA(Pagado.class, bodega)} para activarse solo cuando el pedido pasa a Pagado.
 */
public class BodegaListener implements PedidoListener {

    private final Consumer<String> salida;
    private final List<OrdenAlistamiento> ordenes = new CopyOnWriteArrayList<>();

    public BodegaListener() {
        this(System.out::println);
    }

    public BodegaListener(Consumer<String> salida) {
        this.salida = salida;
    }

    @Override
    public void alRecibir(EventoPedido evento) {
        OrdenAlistamiento orden = new OrdenAlistamiento(evento.pedidoId(), evento.ocurridoEn());
        ordenes.add(orden);
        salida.accept("[BODEGA] Orden de alistamiento generada para el pedido " + orden.pedidoId());
    }

    public List<OrdenAlistamiento> ordenes() {
        return List.copyOf(ordenes);
    }
}
