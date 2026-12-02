package co.edu.uniajc.logistics.domain.exception;

/** Se lanza cuando el estado actual del pedido no admite la acción solicitada. */
public class TransicionInvalidaException extends DominioException {

    private final String estadoActual;
    private final String accion;

    public TransicionInvalidaException(String estadoActual, String accion) {
        super("Transición inválida: no se puede '" + accion + "' un pedido en estado " + estadoActual);
        this.estadoActual = estadoActual;
        this.accion = accion;
    }

    public String getEstadoActual() {
        return estadoActual;
    }

    public String getAccion() {
        return accion;
    }
}
