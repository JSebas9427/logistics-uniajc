package co.edu.uniajc.logistics.state;

/** Pedido en alistamiento: admite envío y cancelación. */
public final class EnPreparacion extends EstadoBase {

    public static final EnPreparacion INSTANCIA = new EnPreparacion();

    private EnPreparacion() {
    }

    @Override
    public EstadoPedido enviar() {
        return Enviado.INSTANCIA;
    }

    @Override
    public EstadoPedido cancelar() {
        return Cancelado.INSTANCIA;
    }

    @Override
    public void autorizarModificacion() {
        // Aún no se ha enviado: se puede modificar, no hace nada.
    }
}
