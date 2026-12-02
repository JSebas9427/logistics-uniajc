package co.edu.uniajc.logistics.state;

/** Estado terminal: el pedido fue cancelado y no admite más acciones. */
public final class Cancelado extends EstadoBase {

    public static final Cancelado INSTANCIA = new Cancelado();

    private Cancelado() {
    }
}
