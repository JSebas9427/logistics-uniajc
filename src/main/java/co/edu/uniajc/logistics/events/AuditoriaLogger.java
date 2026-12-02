package co.edu.uniajc.logistics.events;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** Registra marca de tiempo, estado anterior y estado nuevo de cada transición. */
public class AuditoriaLogger implements PedidoListener {

    private final List<RegistroAuditoria> historial = new CopyOnWriteArrayList<>();

    @Override
    public void alRecibir(EventoPedido evento) {
        historial.add(new RegistroAuditoria(evento.pedidoId(), evento.ocurridoEn(),
                evento.estadoAnterior().nombre(), evento.estadoNuevo().nombre()));
    }

    public List<RegistroAuditoria> historial() {
        return List.copyOf(historial);
    }
}
