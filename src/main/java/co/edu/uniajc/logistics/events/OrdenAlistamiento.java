package co.edu.uniajc.logistics.events;

import java.time.Instant;

/** Orden que la bodega recibe para alistar un pedido ya pagado. */
public record OrdenAlistamiento(String pedidoId, Instant creadaEn) {
}
