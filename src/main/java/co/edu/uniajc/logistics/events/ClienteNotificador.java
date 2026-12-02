package co.edu.uniajc.logistics.events;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/** Simula el envío de un correo/push al cliente con el nuevo estado de su pedido. */
public class ClienteNotificador implements PedidoListener {

    private final Consumer<String> salida;
    private final List<String> enviados = new CopyOnWriteArrayList<>();

    public ClienteNotificador() {
        this(System.out::println);
    }

    public ClienteNotificador(Consumer<String> salida) {
        this.salida = salida;
    }

    @Override
    public void alRecibir(EventoPedido evento) {
        String mensaje = "[CORREO] Para: " + evento.clienteEmail() + " - Tu pedido " + evento.pedidoId()
                + " pasó de " + evento.estadoAnterior().nombre() + " a " + evento.estadoNuevo().nombre();
        enviados.add(mensaje);
        salida.accept(mensaje);
    }

    public List<String> enviados() {
        return List.copyOf(enviados);
    }
}
