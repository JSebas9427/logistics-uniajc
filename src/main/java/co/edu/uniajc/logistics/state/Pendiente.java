package co.edu.uniajc.logistics.state;

/** Estado inicial: admite pago y cancelación. */
public final class Pendiente extends EstadoBase {

    public static final Pendiente INSTANCIA = new Pendiente();

    private Pendiente() {
    }

    @Override
    public EstadoPedido pagar() {
        return Pagado.INSTANCIA;
    }

    @Override
    public EstadoPedido cancelar() {
        return Cancelado.INSTANCIA;
    }

    @Override
    public void autorizarCambioEnvio() {
        // Pendiente (antes del pago) sí permite cambiar el envío: no hace nada.
    }

    @Override
    public void autorizarModificacion() {
        // Aún no se ha enviado: se puede modificar, no hace nada.
    }
}
