package co.edu.uniajc.logistics.state;

import co.edu.uniajc.logistics.domain.exception.OperacionNoPermitidaException;
import co.edu.uniajc.logistics.domain.exception.TransicionInvalidaException;

/**
 * Comportamiento por defecto: toda acción está prohibida. Cada estado concreto
 * sobrescribe únicamente las transiciones que sí permite.
 */
public abstract class EstadoBase implements EstadoPedido {

    @Override
    public String nombre() {
        return getClass().getSimpleName();
    }

    @Override
    public EstadoPedido pagar() {
        throw rechazar("pagar");
    }

    @Override
    public EstadoPedido preparar() {
        throw rechazar("preparar");
    }

    @Override
    public EstadoPedido enviar() {
        throw rechazar("enviar");
    }

    @Override
    public EstadoPedido entregar() {
        throw rechazar("entregar");
    }

    @Override
    public EstadoPedido cancelar() {
        throw rechazar("cancelar");
    }

    @Override
    public void autorizarCambioEnvio() {
        throw rechazar("cambiar la modalidad de envío");
    }

    @Override
    public void autorizarModificacion() {
        throw new OperacionNoPermitidaException("No se puede modificar un pedido en estado " + nombre());
    }

    @Override
    public String toString() {
        return nombre();
    }

    private TransicionInvalidaException rechazar(String accion) {
        return new TransicionInvalidaException(nombre(), accion);
    }
}
