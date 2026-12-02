package co.edu.uniajc.logistics.service;

import java.time.Instant;

/** Registro del motivo exacto por el cual la cadena de validación rechazó un pedido. */
public record RegistroRechazo(String pedidoId, String motivo, Instant instante) {
}
