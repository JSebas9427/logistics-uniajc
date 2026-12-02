package co.edu.uniajc.logistics.command;

import co.edu.uniajc.logistics.domain.Pedido;
import java.math.BigDecimal;
import java.util.Objects;

/** Aplica un descuento al pedido; {@code undo()} restaura el descuento anterior. */
public class AplicarDescuentoCommand implements ComandoPedido {

    private final Pedido pedido;
    private final BigDecimal descuento;
    private BigDecimal descuentoAnterior;

    public AplicarDescuentoCommand(Pedido pedido, BigDecimal descuento) {
        this.pedido = Objects.requireNonNull(pedido, "pedido");
        this.descuento = Objects.requireNonNull(descuento, "descuento");
        if (descuento.signum() < 0) {
            throw new IllegalArgumentException("El descuento no puede ser negativo");
        }
        if (descuento.compareTo(pedido.subtotal()) > 0) {
            throw new IllegalArgumentException("El descuento no puede superar el subtotal del pedido");
        }
    }

    @Override
    public void execute() {
        BigDecimal previo = pedido.getDescuento();
        pedido.setDescuento(descuento); // el estado lanza excepción si el pedido ya fue enviado
        descuentoAnterior = previo;
    }

    @Override
    public void undo() {
        pedido.setDescuento(descuentoAnterior);
    }

    @Override
    public String descripcion() {
        return "Aplicar descuento de " + descuento.toPlainString() + " al pedido " + pedido.getId();
    }
}
