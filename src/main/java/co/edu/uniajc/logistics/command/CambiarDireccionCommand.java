package co.edu.uniajc.logistics.command;

import co.edu.uniajc.logistics.domain.Direccion;
import co.edu.uniajc.logistics.domain.Pedido;
import java.util.Objects;

/** Cambia la dirección de entrega; {@code undo()} restaura la dirección anterior. */
public class CambiarDireccionCommand implements ComandoPedido {

    private final Pedido pedido;
    private final Direccion nuevaDireccion;
    private Direccion direccionAnterior;

    public CambiarDireccionCommand(Pedido pedido, Direccion nuevaDireccion) {
        this.pedido = Objects.requireNonNull(pedido, "pedido");
        this.nuevaDireccion = Objects.requireNonNull(nuevaDireccion, "nuevaDireccion");
    }

    @Override
    public void execute() {
        Direccion previa = pedido.getDireccionEntrega();
        pedido.setDireccionEntrega(nuevaDireccion); // el estado lanza excepción si el pedido ya fue enviado
        direccionAnterior = previa;
    }

    @Override
    public void undo() {
        pedido.setDireccionEntrega(direccionAnterior);
    }

    @Override
    public String descripcion() {
        return "Cambiar dirección del pedido " + pedido.getId() + " a " + nuevaDireccion;
    }
}
