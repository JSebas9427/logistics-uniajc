package co.edu.uniajc.logistics.command;

import java.time.Instant;

/** Línea del historial de auditoría de operaciones administrativas. */
public record EntradaHistorial(Instant instante, String accion, String descripcion) {

    public static final String EJECUTADO = "EJECUTADO";
    public static final String DESHECHO = "DESHECHO";
}
