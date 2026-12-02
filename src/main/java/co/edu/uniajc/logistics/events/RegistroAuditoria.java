package co.edu.uniajc.logistics.events;

import java.time.Instant;

/** Una línea del historial de auditoría: cuándo y de qué estado a qué estado cambió un pedido. */
public record RegistroAuditoria(String pedidoId, Instant instante, String estadoAnterior, String estadoNuevo) {
}
