package co.edu.uniajc.logistics.state;

/** Estado terminal: no admite ninguna modificación. */
public final class Entregado extends EstadoBase {

    public static final Entregado INSTANCIA = new Entregado();

    private Entregado() {
    }
}
