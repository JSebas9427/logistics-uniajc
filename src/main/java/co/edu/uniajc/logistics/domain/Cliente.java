package co.edu.uniajc.logistics.domain;

import java.util.Objects;

/**
 * Cliente del sistema. {@code pedidosPrevios} representa su historial de compras
 * y lo usa el validador de fraude.
 */
public record Cliente(String id, String nombre, String email, int pedidosPrevios) {

    public Cliente {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(nombre, "nombre");
        Objects.requireNonNull(email, "email");
        if (pedidosPrevios < 0) {
            throw new IllegalArgumentException("pedidosPrevios no puede ser negativo");
        }
    }

    public boolean tieneHistorial() {
        return pedidosPrevios > 0;
    }
}
