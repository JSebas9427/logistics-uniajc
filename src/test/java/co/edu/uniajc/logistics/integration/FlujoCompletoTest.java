package co.edu.uniajc.logistics.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import co.edu.uniajc.logistics.command.AplicarDescuentoCommand;
import co.edu.uniajc.logistics.command.HistorialComandos;
import co.edu.uniajc.logistics.domain.Cliente;
import co.edu.uniajc.logistics.domain.Direccion;
import co.edu.uniajc.logistics.domain.ItemPedido;
import co.edu.uniajc.logistics.domain.Pedido;
import co.edu.uniajc.logistics.domain.exception.OperacionNoPermitidaException;
import co.edu.uniajc.logistics.domain.exception.TransicionInvalidaException;
import co.edu.uniajc.logistics.events.AuditoriaLogger;
import co.edu.uniajc.logistics.events.BodegaListener;
import co.edu.uniajc.logistics.events.ClienteNotificador;
import co.edu.uniajc.logistics.events.RegistroAuditoria;
import co.edu.uniajc.logistics.service.ProcesadorPedidos;
import co.edu.uniajc.logistics.shipping.EnvioExpress;
import co.edu.uniajc.logistics.state.Cancelado;
import co.edu.uniajc.logistics.state.Entregado;
import co.edu.uniajc.logistics.state.Enviado;
import co.edu.uniajc.logistics.state.Pendiente;
import co.edu.uniajc.logistics.validation.CadenaValidacionFactory;
import co.edu.uniajc.logistics.validation.InventarioEnMemoria;
import co.edu.uniajc.logistics.validation.ResultadoValidacion;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Casos de uso completos: los cinco patrones colaborando de extremo a extremo. */
class FlujoCompletoTest {

    private final InventarioEnMemoria inventario = new InventarioEnMemoria().agregar("SKU-1", 10);
    private final ClienteNotificador notificador = new ClienteNotificador(mensaje -> { });
    private final AuditoriaLogger auditoria = new AuditoriaLogger();
    private final BodegaListener bodega = new BodegaListener(mensaje -> { });
    private final ProcesadorPedidos procesador = new ProcesadorPedidos(
            CadenaValidacionFactory.porDefecto(inventario), List.of(notificador, auditoria), List.of(bodega));

    private Pedido pedido(int cantidad, String precio, int pedidosPrevios, String pais) {
        return new Pedido(
                new Cliente("c1", "Ana", "ana@mail.com", pedidosPrevios),
                List.of(new ItemPedido("SKU-1", "Producto", cantidad, new BigDecimal(precio), 1.0)),
                new Direccion("Cra 1 # 2-3", "Ciudad", pais));
    }

    private void assertValor(String esperado, BigDecimal real) {
        assertEquals(0, new BigDecimal(esperado).compareTo(real), "esperado " + esperado + " pero fue " + real);
    }

    @Test
    void flujoCompletoDeExtremoAExtremo() {
        Pedido pedido = pedido(2, "50000", 3, "Colombia"); // subtotal 100000

        ResultadoValidacion resultado = procesador.procesar(pedido);
        assertTrue(resultado.esAprobado());
        assertSame(Pendiente.INSTANCIA, pedido.getEstado());

        pedido.setEstrategiaEnvio(new EnvioExpress());
        new HistorialComandos().ejecutar(new AplicarDescuentoCommand(pedido, new BigDecimal("10000")));

        pedido.pagar();
        pedido.preparar();
        pedido.enviar();
        pedido.entregar();

        assertSame(Entregado.INSTANCIA, pedido.getEstado());
        assertValor("109400", pedido.total()); // 100000 - 10000 + 19400 (express)
        assertEquals(List.of("Pagado", "EnPreparacion", "Enviado", "Entregado"),
                auditoria.historial().stream().map(RegistroAuditoria::estadoNuevo).toList());
        assertEquals(4, notificador.enviados().size());
        assertEquals(1, bodega.ordenes().size());
        assertTrue(procesador.rechazos().isEmpty());
    }

    @Test
    void rechazoPorFraudeRegistraMotivoCancelaYNotifica() {
        Pedido pedido = pedido(1, "3000000", 0, "Colombia");

        ResultadoValidacion resultado = procesador.procesar(pedido);

        assertFalse(resultado.esAprobado());
        assertTrue(resultado.motivo().startsWith("Posible fraude"));
        assertSame(Cancelado.INSTANCIA, pedido.getEstado());
        assertEquals(1, procesador.rechazos().size());
        assertEquals(resultado.motivo(), procesador.rechazos().get(0).motivo());
        assertEquals(1, auditoria.historial().size());
        assertEquals("Cancelado", auditoria.historial().get(0).estadoNuevo());
        assertTrue(bodega.ordenes().isEmpty());
    }

    @Test
    void rechazoPorStockConservaElMotivoExacto() {
        ResultadoValidacion resultado = procesador.procesar(pedido(99, "50000", 1, "Colombia"));

        assertEquals("Stock insuficiente para SKU-1: solicitado 99, disponible 10", resultado.motivo());
    }

    @Test
    void rechazoPorCoberturaConservaElMotivoExacto() {
        ResultadoValidacion resultado = procesador.procesar(pedido(1, "50000", 1, "Narnia"));

        assertEquals("Sin ruta logística hacia Narnia", resultado.motivo());
    }

    @Test
    void noSePuedeCancelarUnPedidoEnviadoYNoSeEmitenEventosExtra() {
        Pedido pedido = pedido(1, "50000", 1, "Colombia");
        procesador.procesar(pedido);
        pedido.pagar();
        pedido.preparar();
        pedido.enviar();

        assertThrows(TransicionInvalidaException.class, pedido::cancelar);

        assertSame(Enviado.INSTANCIA, pedido.getEstado());
        assertEquals(3, auditoria.historial().size());
    }

    @Test
    void procesarVariasVecesNoDuplicaLosSuscriptores() {
        Pedido pedido = pedido(1, "50000", 1, "Colombia");
        procesador.procesar(pedido);
        procesador.procesar(pedido);

        pedido.pagar();

        assertEquals(1, auditoria.historial().size());
        assertEquals(1, bodega.ordenes().size());
    }

    @Test
    void elEnvioSoloSeCambiaAntesDelPago() {
        Pedido pedido = pedido(1, "50000", 1, "Colombia");
        procesador.procesar(pedido);
        pedido.setEstrategiaEnvio(new EnvioExpress());

        pedido.pagar();

        assertThrows(TransicionInvalidaException.class, () -> pedido.setEstrategiaEnvio(new EnvioExpress()));
    }

    @Test
    void losComandosSePuedenRevertirSoloAntesDelEnvio() {
        Pedido pedido = pedido(1, "50000", 1, "Colombia");
        procesador.procesar(pedido);
        HistorialComandos operador = new HistorialComandos();

        operador.ejecutar(new AplicarDescuentoCommand(pedido, new BigDecimal("5000")));
        operador.deshacer();
        assertValor("0", pedido.getDescuento());

        pedido.pagar();
        pedido.preparar();
        pedido.enviar();
        assertThrows(OperacionNoPermitidaException.class,
                () -> operador.ejecutar(new AplicarDescuentoCommand(pedido, new BigDecimal("5000"))));
    }
}
