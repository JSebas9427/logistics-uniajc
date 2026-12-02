package co.edu.uniajc.logistics.command;

/** Contrato del patrón Command: una operación administrativa sobre un pedido que puede deshacerse. */
public interface ComandoPedido {

    void execute();

    void undo();

    String descripcion();
}
