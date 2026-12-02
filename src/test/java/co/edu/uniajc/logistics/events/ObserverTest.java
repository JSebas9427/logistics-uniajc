package co.edu.uniajc.logistics.events;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import co.edu.uniajc.logistics.domain.Cliente;
import co.edu.uniajc.logistics.domain.Direccion;
import co.edu.uniajc.logistics.domain.ItemPedido;
import co.edu.uniajc.logistics.domain.Pedido;
import co.edu.uniajc.logistics.domain.exception.TransicionInvalidaException;
import co.edu.uniajc.logistics.state.Pagado;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ObserverTest {

    private Pedido nuevoPedido() {
        return new Pedido(
                new Cliente("c1", "Ana", "ana@mail.com", 1),
                List.of(new ItemPedido("SKU-1", "Producto", 1, new BigDecimal("1000"), 1.0)),
                new Direccion("Cra 1 # 2-3", "Cali", "Colombia"));
    }

    @Test
    void cadaTransicionExitosaNotificaATodosLosSuscriptoresGenerales() {
        Pedido pedido = nuevoPedido();
        ClienteNotificador notificador = new ClienteNotificador(mensaje -> { });
        AuditoriaLogger auditoria = new AuditoriaLogger();
        pedido.getPublicador().suscribir(notificador);
        pedido.getPublicador().suscribir(auditoria);

        pedido.pagar();
        pedido.preparar();

        assertEquals(2, notificador.enviados().size());
        assertEquals(2, auditoria.historial().size());
    }

    @Test
    void elNotificadorInformaElNuevoEstadoAlCorreoDelCliente() {
        Pedido pedido = nuevoPedido();
        ClienteNotificador notificador = new ClienteNotificador(mensaje -> { });
        pedido.getPublicador().suscribir(notificador);

        pedido.pagar();

        String mensaje = notificador.enviados().get(0);
        assertTrue(mensaje.contains("ana@mail.com"));
        assertTrue(mensaje.contains("Pagado"));
    }

    @Test
    void bodegaSoloSeActivaCuandoElPedidoPasaAPagado() {
        Pedido pedido = nuevoPedido();
        BodegaListener bodega = new BodegaListener(mensaje -> { });
        pedido.getPublicador().suscribirA(Pagado.class, bodega);

        pedido.pagar();
        pedido.preparar();
        pedido.enviar();
        pedido.entregar();

        assertEquals(1, bodega.ordenes().size());
        assertEquals(pedido.getId(), bodega.ordenes().get(0).pedidoId());
    }

    @Test
    void bodegaNoSeActivaSiElPedidoSeCancelaSinPagar() {
        Pedido pedido = nuevoPedido();
        BodegaListener bodega = new BodegaListener(mensaje -> { });
        pedido.getPublicador().suscribirA(Pagado.class, bodega);

        pedido.cancelar();

        assertTrue(bodega.ordenes().isEmpty());
    }

    @Test
    void auditoriaRegistraEstadoAnteriorNuevoYMarcaDeTiempoEnOrden() {
        Pedido pedido = nuevoPedido();
        AuditoriaLogger auditoria = new AuditoriaLogger();
        pedido.getPublicador().suscribir(auditoria);

        pedido.pagar();
        pedido.preparar();

        List<RegistroAuditoria> historial = auditoria.historial();
        assertEquals("Pendiente", historial.get(0).estadoAnterior());
        assertEquals("Pagado", historial.get(0).estadoNuevo());
        assertEquals("Pagado", historial.get(1).estadoAnterior());
        assertEquals("EnPreparacion", historial.get(1).estadoNuevo());
        assertFalse(historial.get(1).instante().isBefore(historial.get(0).instante()));
    }

    @Test
    void unaTransicionInvalidaNoEmiteEventos() {
        Pedido pedido = nuevoPedido();
        AuditoriaLogger auditoria = new AuditoriaLogger();
        pedido.getPublicador().suscribir(auditoria);

        assertThrows(TransicionInvalidaException.class, pedido::preparar);

        assertTrue(auditoria.historial().isEmpty());
    }

    @Test
    void desuscribirDetieneLasNotificaciones() {
        Pedido pedido = nuevoPedido();
        AuditoriaLogger auditoria = new AuditoriaLogger();
        pedido.getPublicador().suscribir(auditoria);
        pedido.pagar();

        pedido.getPublicador().desuscribir(auditoria);
        pedido.preparar();

        assertEquals(1, auditoria.historial().size());
    }

    @Test
    void principioAbiertoCerradoSePuedeAgregarUnSuscriptorSinModificarCodigoExistente() {
        Pedido pedido = nuevoPedido();
        List<String> analitica = new ArrayList<>();
        // Nuevo módulo (panel de analítica) definido solo aquí.
        PedidoListener panel = evento -> analitica.add(evento.estadoNuevo().nombre());
        pedido.getPublicador().suscribir(panel);

        pedido.pagar();
        pedido.cancelar();

        assertEquals(List.of("Pagado", "Cancelado"), analitica);
    }
}
