package co.edu.uniajc.logistics.command;

import co.edu.uniajc.logistics.domain.exception.OperacionNoPermitidaException;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Invoker del patrón Command: ejecuta comandos, los apila para poder deshacerlos (LIFO)
 * y conserva un historial de auditoría de lo ejecutado y lo deshecho.
 */
public class HistorialComandos {

    private final Deque<ComandoPedido> pila = new ArrayDeque<>();
    private final List<EntradaHistorial> auditoria = new CopyOnWriteArrayList<>();

    /** Si el comando lanza excepción, no se apila ni se audita. */
    public void ejecutar(ComandoPedido comando) {
        Objects.requireNonNull(comando, "comando");
        comando.execute();
        pila.push(comando);
        auditoria.add(new EntradaHistorial(Instant.now(), EntradaHistorial.EJECUTADO, comando.descripcion()));
    }

    /** Deshace el último comando. Si el undo no es posible (p. ej. ya se envió), el comando sigue en la pila. */
    public void deshacer() {
        ComandoPedido ultimo = Optional.ofNullable(pila.peek())
                .orElseThrow(() -> new OperacionNoPermitidaException("No hay operaciones para deshacer"));
        ultimo.undo();
        pila.pop();
        auditoria.add(new EntradaHistorial(Instant.now(), EntradaHistorial.DESHECHO, ultimo.descripcion()));
    }

    public int pendientesDeDeshacer() {
        return pila.size();
    }

    public List<EntradaHistorial> auditoria() {
        return List.copyOf(auditoria);
    }
}
