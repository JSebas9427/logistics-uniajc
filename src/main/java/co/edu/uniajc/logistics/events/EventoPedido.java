package co.edu.uniajc.logistics.events;

import co.edu.uniajc.logistics.state.EstadoPedido;
import java.time.Instant;
import java.util.Objects;

/**
 * Evento inmutable emitido en cada transición exitosa de estado. Solo lleva datos
 * (no el Pedido) para que {@code events} no dependa de {@code domain}.
 */
public record EventoPedido(String pedidoId, String clienteEmail, EstadoPedido estadoAnterior,
                           EstadoPedido estadoNuevo, Instant ocurridoEn) {

    public EventoPedido {
        Objects.requireNonNull(pedidoId, "pedidoId");
        Objects.requireNonNull(clienteEmail, "clienteEmail");
        Objects.requireNonNull(estadoAnterior, "estadoAnterior");
        Objects.requireNonNull(estadoNuevo, "estadoNuevo");
        Objects.requireNonNull(ocurridoEn, "ocurridoEn");
    }
}
