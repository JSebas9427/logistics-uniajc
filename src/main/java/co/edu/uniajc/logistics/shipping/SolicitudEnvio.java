package co.edu.uniajc.logistics.shipping;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Datos que una estrategia necesita para calcular el envío. Vive en este paquete
 * para que {@code shipping} no dependa de {@code domain} (sin ciclos).
 */
public record SolicitudEnvio(double pesoKg, BigDecimal valorDeclarado, String paisDestino) {

    public SolicitudEnvio {
        Objects.requireNonNull(valorDeclarado, "valorDeclarado");
        Objects.requireNonNull(paisDestino, "paisDestino");
    }
}
