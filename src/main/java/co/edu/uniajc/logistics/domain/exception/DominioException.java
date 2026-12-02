package co.edu.uniajc.logistics.domain.exception;

/** Raíz de las excepciones de dominio controladas del motor de pedidos. */
public abstract class DominioException extends RuntimeException {

    protected DominioException(String mensaje) {
        super(mensaje);
    }
}
