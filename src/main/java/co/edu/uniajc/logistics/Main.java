package co.edu.uniajc.logistics;

import co.edu.uniajc.logistics.command.AplicarDescuentoCommand;
import co.edu.uniajc.logistics.command.CambiarDireccionCommand;
import co.edu.uniajc.logistics.command.HistorialComandos;
import co.edu.uniajc.logistics.domain.Cliente;
import co.edu.uniajc.logistics.domain.Direccion;
import co.edu.uniajc.logistics.domain.ItemPedido;
import co.edu.uniajc.logistics.domain.Pedido;
import co.edu.uniajc.logistics.domain.exception.TransicionInvalidaException;
import co.edu.uniajc.logistics.events.AuditoriaLogger;
import co.edu.uniajc.logistics.events.BodegaListener;
import co.edu.uniajc.logistics.events.ClienteNotificador;
import co.edu.uniajc.logistics.service.ProcesadorPedidos;
import co.edu.uniajc.logistics.shipping.EnvioExpress;
import co.edu.uniajc.logistics.validation.CadenaValidacionFactory;
import co.edu.uniajc.logistics.validation.Inventario;
import co.edu.uniajc.logistics.validation.InventarioEnMemoria;
import co.edu.uniajc.logistics.validation.ResultadoValidacion;
import java.math.BigDecimal;
import java.util.List;

/** Demo end-to-end: un pedido exitoso (con los 5 patrones) y uno rechazado por fraude. */
public class Main {

    public static void main(String[] args) {
        Inventario inventario = new InventarioEnMemoria().agregar("LAP-01", 5).agregar("MOUSE-02", 20);
        ClienteNotificador notificador = new ClienteNotificador();
        BodegaListener bodega = new BodegaListener();
        AuditoriaLogger auditoria = new AuditoriaLogger();
        ProcesadorPedidos procesador = new ProcesadorPedidos(
                CadenaValidacionFactory.porDefecto(inventario), List.of(notificador, auditoria), List.of(bodega));

        escenarioExitoso(procesador);
        escenarioRechazado(procesador);

        titulo("Historial de auditoría");
        auditoria.historial().forEach(r -> System.out.println(
                r.instante() + " | " + r.pedidoId().substring(0, 8) + " | " + r.estadoAnterior() + " -> " + r.estadoNuevo()));
    }

    private static void escenarioExitoso(ProcesadorPedidos procesador) {
        titulo("ESCENARIO 1: pedido exitoso");
        Cliente ana = new Cliente("C-001", "Ana Gómez", "ana@mail.com", 4);
        Pedido pedido = new Pedido(ana,
                List.of(new ItemPedido("LAP-01", "Portátil", 1, new BigDecimal("1800000"), 2.5),
                        new ItemPedido("MOUSE-02", "Mouse", 2, new BigDecimal("45000"), 0.2)),
                new Direccion("Cra 15 # 20-30", "Cali", "Colombia"));
        mostrar("Creado (envío " + pedido.getEstrategiaEnvio().nombre() + ")", pedido);

        pedido.setEstrategiaEnvio(new EnvioExpress()); // Strategy: cambio en tiempo de ejecución
        mostrar("Cliente cambia a envío " + pedido.getEstrategiaEnvio().nombre(), pedido);

        ResultadoValidacion resultado = procesador.procesar(pedido); // Chain of Responsibility
        System.out.println("Validación: " + (resultado.esAprobado() ? "APROBADO" : "RECHAZADO: " + resultado.motivo()));

        HistorialComandos operador = new HistorialComandos(); // Command
        operador.ejecutar(new AplicarDescuentoCommand(pedido, new BigDecimal("50000")));
        operador.ejecutar(new CambiarDireccionCommand(pedido, new Direccion("Av 6N # 25-10", "Cali", "Colombia")));
        operador.deshacer(); // revierte el cambio de dirección
        mostrar("Operador: descuento aplicado y cambio de dirección deshecho", pedido);

        pedido.pagar(); // State + Observer
        pedido.preparar();
        pedido.enviar();
        try {
            pedido.cancelar();
        } catch (TransicionInvalidaException e) {
            System.out.println("Cancelación bloqueada: " + e.getMessage());
        }
        pedido.entregar();
        mostrar("Final", pedido);
    }

    private static void escenarioRechazado(ProcesadorPedidos procesador) {
        titulo("ESCENARIO 2: pedido rechazado por fraude");
        Cliente luis = new Cliente("C-002", "Luis Pérez", "luis@mail.com", 0);
        Pedido pedido = new Pedido(luis,
                List.of(new ItemPedido("LAP-01", "Portátil", 1, new BigDecimal("3200000"), 2.5)),
                new Direccion("Calle 9 # 4-12", "Bogotá", "Colombia"));

        ResultadoValidacion resultado = procesador.procesar(pedido);
        System.out.println("Validación: " + (resultado.esAprobado() ? "APROBADO" : "RECHAZADO: " + resultado.motivo()));
        mostrar("Final", pedido);
    }

    private static void mostrar(String etiqueta, Pedido pedido) {
        System.out.println("> " + etiqueta + " | estado: " + pedido.getEstado().nombre()
                + " | envío: " + pedido.costoEnvio().toPlainString()
                + " | descuento: " + pedido.getDescuento().toPlainString()
                + " | TOTAL: " + pedido.total().toPlainString()
                + " | destino: " + pedido.getDireccionEntrega());
    }

    private static void titulo(String texto) {
        System.out.println("\n=== " + texto + " ===");
    }
}
