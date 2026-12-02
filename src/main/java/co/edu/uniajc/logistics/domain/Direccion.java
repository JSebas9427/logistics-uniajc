package co.edu.uniajc.logistics.domain;

import java.util.Objects;

/** Dirección de entrega. Inmutable: para "cambiarla" se reemplaza la instancia completa. */
public record Direccion(String calle, String ciudad, String pais) {

    public Direccion {
        Objects.requireNonNull(calle, "calle");
        Objects.requireNonNull(ciudad, "ciudad");
        Objects.requireNonNull(pais, "pais");
    }

    @Override
    public String toString() {
        return calle + ", " + ciudad + ", " + pais;
    }
}
