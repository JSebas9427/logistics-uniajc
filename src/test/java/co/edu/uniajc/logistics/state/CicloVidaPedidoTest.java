package co.edu.uniajc.logistics.state;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import co.edu.uniajc.logistics.domain.Cliente;
import co.edu.uniajc.logistics.domain.Direccion;
import co.edu.uniajc.logistics.domain.ItemPedido;
import co.edu.uniajc.logistics.domain.Pedido;
import co.edu.uniajc.logistics.domain.exception.OperacionNoPermitidaException;
import co.edu.uniajc.logistics.domain.exception.TransicionInvalidaException;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class CicloVidaPedidoTest {

    private Pedido nuevoPedido() {
        return new Pedido(
                new Cliente("c1", "Ana", "ana@mail.com", 1),
                List.of(new ItemPedido("SKU-1", "Producto", 1, new BigDecimal("1000"), 1.0)),
                new Direccion("Cra 1 # 2-3", "Cali", "Colombia"));
    }

    @Test
    void flujoFelizRecorreTodosLosEstados() {
        Pedido pedido = nuevoPedido();
        assertSame(Pendiente.INSTANCIA, pedido.getEstado());

        pedido.pagar();
        assertSame(Pagado.INSTANCIA, pedido.getEstado());
        pedido.preparar();
        assertSame(EnPreparacion.INSTANCIA, pedido.getEstado());
        pedido.enviar();
        assertSame(Enviado.INSTANCIA, pedido.getEstado());
        pedido.entregar();
        assertSame(Entregado.INSTANCIA, pedido.getEstado());
    }

    @Test
    void noSePuedePrepararUnPedidoSinPagar() {
        Pedido pedido = nuevoPedido();

        TransicionInvalidaException ex = assertThrows(TransicionInvalidaException.class, pedido::preparar);

        assertEquals("Pendiente", ex.getEstadoActual());
        assertEquals("preparar", ex.getAccion());
        assertSame(Pendiente.INSTANCIA, pedido.getEstado());
    }

    @Test
    void sePuedeCancelarEnPendientePagadoYEnPreparacion() {
        Pedido pendiente = nuevoPedido();
        pendiente.cancelar();
        assertSame(Cancelado.INSTANCIA, pendiente.getEstado());

        Pedido pagado = nuevoPedido();
        pagado.pagar();
        pagado.cancelar();
        assertSame(Cancelado.INSTANCIA, pagado.getEstado());

        Pedido enPreparacion = nuevoPedido();
        enPreparacion.pagar();
        enPreparacion.preparar();
        enPreparacion.cancelar();
        assertSame(Cancelado.INSTANCIA, enPreparacion.getEstado());
    }

    @Test
    void cancelarUnPedidoEnviadoLanzaExcepcionDeDominio() {
        Pedido pedido = nuevoPedido();
        pedido.pagar();
        pedido.preparar();
        pedido.enviar();

        assertThrows(TransicionInvalidaException.class, pedido::cancelar);
        assertSame(Enviado.INSTANCIA, pedido.getEstado());
    }

    @Test
    void entregadoEsTerminalYNoAdmiteModificaciones() {
        Pedido pedido = nuevoPedido();
        pedido.pagar();
        pedido.preparar();
        pedido.enviar();
        pedido.entregar();

        assertThrows(TransicionInvalidaException.class, pedido::pagar);
        assertThrows(TransicionInvalidaException.class, pedido::preparar);
        assertThrows(TransicionInvalidaException.class, pedido::enviar);
        assertThrows(TransicionInvalidaException.class, pedido::entregar);
        assertThrows(TransicionInvalidaException.class, pedido::cancelar);
        assertSame(Entregado.INSTANCIA, pedido.getEstado());
    }

    @Test
    void canceladoEsTerminal() {
        Pedido pedido = nuevoPedido();
        pedido.cancelar();

        assertThrows(TransicionInvalidaException.class, pedido::pagar);
        assertThrows(TransicionInvalidaException.class, pedido::cancelar);
    }

    @Test
    void noSePuedeSaltarEstadosNiRepetirTransiciones() {
        Pedido pedido = nuevoPedido();
        assertThrows(TransicionInvalidaException.class, pedido::enviar);
        assertThrows(TransicionInvalidaException.class, pedido::entregar);

        pedido.pagar();
        assertThrows(TransicionInvalidaException.class, pedido::pagar);
        assertThrows(TransicionInvalidaException.class, pedido::enviar);
    }

    @Test
    void soloSePermiteModificarAntesDelEnvio() {
        assertDoesNotThrow(Pendiente.INSTANCIA::autorizarModificacion);
        assertDoesNotThrow(Pagado.INSTANCIA::autorizarModificacion);
        assertDoesNotThrow(EnPreparacion.INSTANCIA::autorizarModificacion);
        assertThrows(OperacionNoPermitidaException.class, Enviado.INSTANCIA::autorizarModificacion);
        assertThrows(OperacionNoPermitidaException.class, Entregado.INSTANCIA::autorizarModificacion);
        assertThrows(OperacionNoPermitidaException.class, Cancelado.INSTANCIA::autorizarModificacion);
    }
}
