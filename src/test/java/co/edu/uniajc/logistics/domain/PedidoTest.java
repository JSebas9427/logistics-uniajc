package co.edu.uniajc.logistics.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class PedidoTest {

    private final Cliente cliente = new Cliente("c1", "Ana", "ana@mail.com", 2);
    private final Direccion direccion = new Direccion("Cra 1 # 2-3", "Cali", "Colombia");

    private ItemPedido item(int cantidad, String precio, double peso) {
        return new ItemPedido("SKU-1", "Producto", cantidad, new BigDecimal(precio), peso);
    }

    @Test
    void calculaSubtotalYPesoTotal() {
        Pedido pedido = new Pedido(cliente, List.of(item(2, "10000", 1.5), item(1, "5000", 0.5)), direccion);

        assertEquals(0, new BigDecimal("25000").compareTo(pedido.subtotal()));
        assertEquals(3.5, pedido.pesoTotalKg(), 0.0001);
    }

    @Test
    void noPermitePedidoSinItems() {
        assertThrows(IllegalArgumentException.class, () -> new Pedido(cliente, List.of(), direccion));
    }

    @Test
    void itemRechazaCantidadInvalida() {
        assertThrows(IllegalArgumentException.class, () -> item(0, "1000", 1));
    }

    @Test
    void clienteIndicaSiTieneHistorial() {
        assertTrue(cliente.tieneHistorial());
        assertFalse(new Cliente("c2", "Luis", "luis@mail.com", 0).tieneHistorial());
    }

    @Test
    void permiteCambiarDireccionYDescuento() {
        Pedido pedido = new Pedido(cliente, List.of(item(1, "1000", 1)), direccion);
        Direccion nueva = new Direccion("Av 5 # 10-20", "Bogotá", "Colombia");

        pedido.setDireccionEntrega(nueva);
        pedido.setDescuento(new BigDecimal("100"));

        assertEquals(nueva, pedido.getDireccionEntrega());
        assertEquals(new BigDecimal("100"), pedido.getDescuento());
    }
}
