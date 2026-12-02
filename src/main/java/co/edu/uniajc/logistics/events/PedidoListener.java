package co.edu.uniajc.logistics.events;

/** Contrato del patrón Observer: cualquier módulo interesado en los cambios de estado de un pedido. */
public interface PedidoListener {

    void alRecibir(EventoPedido evento);
}
