package co.edu.uniajc.logistics.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import co.edu.uniajc.logistics.domain.Cliente;
import co.edu.uniajc.logistics.domain.Direccion;
import co.edu.uniajc.logistics.domain.ItemPedido;
import co.edu.uniajc.logistics.domain.Pedido;
import co.edu.uniajc.logistics.domain.exception.OperacionNoPermitidaException;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class CommandUndoTest {

    private final Direccion direccionOriginal = new Direccion("Cra 1 # 2-3", "Cali", "Colombia");
    private final Direccion direccionNueva = new Direccion("Av 5 # 10-20", "Bogotá", "Colombia");

    private Pedido nuevoPedido() {
        return new Pedido(
                new Cliente("c1", "Ana", "ana@mail.com", 1),
                List.of(new ItemPedido("SKU-1", "Producto", 1, new BigDecimal("100000"), 1.0)),
                direccionOriginal);
    }

    private void assertValor(String esperado, BigDecimal real) {
        assertEquals(0, new BigDecimal(esperado).compareTo(real), "esperado " + esperado + " pero fue " + real);
    }

    private void enviar(Pedido pedido) {
        pedido.pagar();
        pedido.preparar();
        pedido.enviar();
    }

    @Test
    void aplicarDescuentoCambiaElTotalYUndoLoRestaura() {
        Pedido pedido = nuevoPedido();
        BigDecimal totalOriginal = pedido.total();
        HistorialComandos historial = new HistorialComandos();

        historial.ejecutar(new AplicarDescuentoCommand(pedido, new BigDecimal("10000")));
        assertValor("10000", pedido.getDescuento());
        assertEquals(0, totalOriginal.subtract(new BigDecimal("10000")).compareTo(pedido.total()));

        historial.deshacer();
        assertValor("0", pedido.getDescuento());
        assertEquals(0, totalOriginal.compareTo(pedido.total()));
    }

    @Test
    void cambiarDireccionYUndoLaRestaura() {
        Pedido pedido = nuevoPedido();
        HistorialComandos historial = new HistorialComandos();

        historial.ejecutar(new CambiarDireccionCommand(pedido, direccionNueva));
        assertEquals(direccionNueva, pedido.getDireccionEntrega());

        historial.deshacer();
        assertEquals(direccionOriginal, pedido.getDireccionEntrega());
    }

    @Test
    void undoDeshaceEnOrdenInverso() {
        Pedido pedido = nuevoPedido();
        HistorialComandos historial = new HistorialComandos();
        historial.ejecutar(new AplicarDescuentoCommand(pedido, new BigDecimal("5000")));
        historial.ejecutar(new CambiarDireccionCommand(pedido, direccionNueva));

        historial.deshacer(); // primero la dirección
        assertEquals(direccionOriginal, pedido.getDireccionEntrega());
        assertValor("5000", pedido.getDescuento());

        historial.deshacer(); // luego el descuento
        assertValor("0", pedido.getDescuento());
        assertEquals(0, historial.pendientesDeDeshacer());
    }

    @Test
    void noSePuedeModificarUnPedidoYaEnviado() {
        Pedido pedido = nuevoPedido();
        enviar(pedido);
        HistorialComandos historial = new HistorialComandos();

        assertThrows(OperacionNoPermitidaException.class,
                () -> historial.ejecutar(new AplicarDescuentoCommand(pedido, new BigDecimal("1000"))));
        assertThrows(OperacionNoPermitidaException.class,
                () -> historial.ejecutar(new CambiarDireccionCommand(pedido, direccionNueva)));

        assertEquals(0, historial.pendientesDeDeshacer());
        assertEquals(direccionOriginal, pedido.getDireccionEntrega());
    }

    @Test
    void noSePuedeDeshacerUnCambioDespuesDelEnvio() {
        Pedido pedido = nuevoPedido();
        HistorialComandos historial = new HistorialComandos();
        pedido.pagar();
        historial.ejecutar(new AplicarDescuentoCommand(pedido, new BigDecimal("8000")));
        pedido.preparar();
        pedido.enviar();

        assertThrows(OperacionNoPermitidaException.class, historial::deshacer);

        assertValor("8000", pedido.getDescuento());
        assertEquals(1, historial.pendientesDeDeshacer());
    }

    @Test
    void sePuedeModificarEnPendientePagadoYEnPreparacion() {
        Pedido pedido = nuevoPedido();
        HistorialComandos historial = new HistorialComandos();

        historial.ejecutar(new CambiarDireccionCommand(pedido, direccionNueva));
        pedido.pagar();
        historial.ejecutar(new AplicarDescuentoCommand(pedido, new BigDecimal("1000")));
        pedido.preparar();
        historial.ejecutar(new AplicarDescuentoCommand(pedido, new BigDecimal("2000")));

        assertEquals(3, historial.pendientesDeDeshacer());
        assertValor("2000", pedido.getDescuento());
    }

    @Test
    void deshacerSinOperacionesLanzaExcepcionDeDominio() {
        assertThrows(OperacionNoPermitidaException.class, () -> new HistorialComandos().deshacer());
    }

    @Test
    void elHistorialDeAuditoriaRegistraLoEjecutadoYLoDeshecho() {
        Pedido pedido = nuevoPedido();
        HistorialComandos historial = new HistorialComandos();

        historial.ejecutar(new CambiarDireccionCommand(pedido, direccionNueva));
        historial.deshacer();

        List<EntradaHistorial> auditoria = historial.auditoria();
        assertEquals(2, auditoria.size());
        assertEquals(EntradaHistorial.EJECUTADO, auditoria.get(0).accion());
        assertEquals(EntradaHistorial.DESHECHO, auditoria.get(1).accion());
    }

    @Test
    void elDescuentoDebeSerValido() {
        Pedido pedido = nuevoPedido();

        assertThrows(IllegalArgumentException.class,
                () -> new AplicarDescuentoCommand(pedido, new BigDecimal("-1")));
        assertThrows(IllegalArgumentException.class,
                () -> new AplicarDescuentoCommand(pedido, new BigDecimal("100001")));
    }
}
