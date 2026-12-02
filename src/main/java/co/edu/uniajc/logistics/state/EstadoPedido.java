package co.edu.uniajc.logistics.state;

/**
 * Contrato del patrón State. Cada acción devuelve el estado siguiente o lanza
 * {@code TransicionInvalidaException} si el estado actual no la admite.
 * Los estados no conocen a {@code Pedido}: así se evita la dependencia circular.
 */
public interface EstadoPedido {

    String nombre();

    EstadoPedido pagar();

    EstadoPedido preparar();

    EstadoPedido enviar();

    EstadoPedido entregar();

    EstadoPedido cancelar();

    /** Indica si un operador aún puede modificar el pedido (lo usa el patrón Command). */
    boolean permiteModificacion();
}
