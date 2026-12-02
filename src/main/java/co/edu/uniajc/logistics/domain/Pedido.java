package co.edu.uniajc.logistics.domain;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Entidad central del motor. En las fases siguientes se le agregan:
 * estado (State), estrategia de envío (Strategy) y publicación de eventos (Observer).
 */
public class Pedido {

    private final String id;
    private final Cliente cliente;
    private final List<ItemPedido> items;
    private Direccion direccionEntrega;
    private BigDecimal descuento = BigDecimal.ZERO;

    public Pedido(Cliente cliente, List<ItemPedido> items, Direccion direccionEntrega) {
        this.id = UUID.randomUUID().toString();
        this.cliente = Objects.requireNonNull(cliente, "cliente");
        this.items = List.copyOf(Objects.requireNonNull(items, "items"));
        this.direccionEntrega = Objects.requireNonNull(direccionEntrega, "direccionEntrega");
        if (this.items.isEmpty()) {
            throw new IllegalArgumentException("El pedido debe tener al menos un ítem");
        }
    }

    public String getId() {
        return id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public List<ItemPedido> getItems() {
        return items;
    }

    public Direccion getDireccionEntrega() {
        return direccionEntrega;
    }

    public void setDireccionEntrega(Direccion direccionEntrega) {
        this.direccionEntrega = Objects.requireNonNull(direccionEntrega, "direccionEntrega");
    }

    public BigDecimal getDescuento() {
        return descuento;
    }

    public void setDescuento(BigDecimal descuento) {
        this.descuento = Objects.requireNonNull(descuento, "descuento");
    }

    /** Suma de los subtotales de los ítems, sin descuento ni envío. */
    public BigDecimal subtotal() {
        return items.stream().map(ItemPedido::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public double pesoTotalKg() {
        return items.stream().mapToDouble(ItemPedido::pesoTotalKg).sum();
    }
}
