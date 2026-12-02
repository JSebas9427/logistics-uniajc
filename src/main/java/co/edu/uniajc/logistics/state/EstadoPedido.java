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

    /** Lanza TransicionInvalidaException si ya no se puede cambiar la modalidad de envío (solo antes del pago). */
    void autorizarCambioEnvio();

    /**
     * Lanza OperacionNoPermitidaException si el pedido ya no admite modificaciones administrativas
     * (descuentos, cambio de dirección). Solo se permite antes del envío.
     */
    void autorizarModificacion();
}
