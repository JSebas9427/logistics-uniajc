package co.edu.uniajc.logistics.domain;

import java.math.BigDecimal;
import java.util.Objects;

/** Línea de un pedido: producto, cantidad, precio unitario y peso unitario. */
public record ItemPedido(String sku, String nombre, int cantidad, BigDecimal precioUnitario, double pesoUnitarioKg) {

    public ItemPedido {
        Objects.requireNonNull(sku, "sku");
        Objects.requireNonNull(nombre, "nombre");
        Objects.requireNonNull(precioUnitario, "precioUnitario");
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero");
        }
        if (precioUnitario.signum() < 0) {
            throw new IllegalArgumentException("El precio no puede ser negativo");
        }
        if (pesoUnitarioKg < 0) {
            throw new IllegalArgumentException("El peso no puede ser negativo");
        }
    }

    public BigDecimal subtotal() {
        return precioUnitario.multiply(BigDecimal.valueOf(cantidad));
    }

    public double pesoTotalKg() {
        return pesoUnitarioKg * cantidad;
    }
}
