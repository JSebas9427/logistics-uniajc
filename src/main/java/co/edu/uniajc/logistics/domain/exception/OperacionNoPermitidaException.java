package co.edu.uniajc.logistics.domain.exception;

/** Se lanza cuando una operación administrativa (comando) no es válida para el estado actual. */
public class OperacionNoPermitidaException extends DominioException {

    public OperacionNoPermitidaException(String mensaje) {
        super(mensaje);
    }
}
