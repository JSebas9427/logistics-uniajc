package co.edu.uniajc.logistics.domain.exception;

/** Se lanza cuando un validador de la cadena rechaza el pedido; conserva el motivo exacto. */
public class PedidoRechazadoException extends DominioException {

    private final String motivo;

    public PedidoRechazadoException(String motivo) {
        super("Pedido rechazado: " + motivo);
        this.motivo = motivo;
    }

    public String getMotivo() {
        return motivo;
    }
}
