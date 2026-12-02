package co.edu.uniajc.logistics.state;

/** Pedido despachado: solo admite entrega. Cancelar lanza excepción de dominio (heredada de EstadoBase). */
public final class Enviado extends EstadoBase {

    public static final Enviado INSTANCIA = new Enviado();

    private Enviado() {
    }

    @Override
    public EstadoPedido entregar() {
        return Entregado.INSTANCIA;
    }
}
