package co.edu.uniajc.logistics.events;

import co.edu.uniajc.logistics.state.EstadoPedido;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Stream;

/**
 * Sujeto del patrón Observer. Admite suscriptores generales (todas las transiciones) y suscriptores
 * por estado de destino (p. ej. solo cuando el pedido pasa a Pagado), sin condicionales.
 */
public class PublicadorEventos {

    private final List<PedidoListener> generales = new CopyOnWriteArrayList<>();
    private final Map<Class<? extends EstadoPedido>, List<PedidoListener>> porEstadoNuevo =
            new ConcurrentHashMap<>();

    /** Recibe todas las transiciones. */
    public void suscribir(PedidoListener listener) {
        generales.add(Objects.requireNonNull(listener, "listener"));
    }

    /** Recibe únicamente las transiciones cuyo estado nuevo es del tipo indicado. */
    public void suscribirA(Class<? extends EstadoPedido> estadoNuevo, PedidoListener listener) {
        Objects.requireNonNull(estadoNuevo, "estadoNuevo");
        Objects.requireNonNull(listener, "listener");
        porEstadoNuevo.computeIfAbsent(estadoNuevo, clave -> new CopyOnWriteArrayList<>()).add(listener);
    }

    public void desuscribir(PedidoListener listener) {
        generales.remove(listener);
        porEstadoNuevo.values().forEach(lista -> lista.remove(listener));
    }

    public void publicar(EventoPedido evento) {
        List<PedidoListener> especificos = porEstadoNuevo.getOrDefault(evento.estadoNuevo().getClass(), List.of());
        Stream.concat(generales.stream(), especificos.stream()).forEach(listener -> listener.alRecibir(evento));
    }
}
