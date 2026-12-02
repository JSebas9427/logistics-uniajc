package co.edu.uniajc.logistics.state;

/** Pedido pagado: admite preparación y cancelación. */
public final class Pagado extends EstadoBase {

    public static final Pagado INSTANCIA = new Pagado();

    private Pagado() {
    }

    @Override
    public EstadoPedido preparar() {
        return EnPreparacion.INSTANCIA;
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
