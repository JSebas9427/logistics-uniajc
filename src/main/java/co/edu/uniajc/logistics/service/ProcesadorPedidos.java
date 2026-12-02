package co.edu.uniajc.logistics.service;

import co.edu.uniajc.logistics.domain.Pedido;
import co.edu.uniajc.logistics.events.PedidoListener;
import co.edu.uniajc.logistics.events.PublicadorEventos;
import co.edu.uniajc.logistics.state.Pagado;
import co.edu.uniajc.logistics.validation.ResultadoValidacion;
import co.edu.uniajc.logistics.validation.Validador;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Fachada que orquesta los patrones: conecta los observadores al pedido, lo pasa por la cadena de
 * validación y, si es rechazado, registra el motivo y lo cancela (lo que dispara a los observadores).
 * Todas sus dependencias llegan por constructor y son abstracciones (Validador, PedidoListener).
 */
public class ProcesadorPedidos {

    private final Validador cadena;
    private final List<PedidoListener> suscriptoresGenerales;
    private final List<PedidoListener> suscriptoresAlPagar;
    private final Map<String, Boolean> registrados = new ConcurrentHashMap<>();
    private final List<RegistroRechazo> rechazos = new CopyOnWriteArrayList<>();

    /**
     * @param cadena                primer eslabón de la cadena de validación
     * @param suscriptoresGenerales reciben todas las transiciones (cliente, auditoría, analítica...)
     * @param suscriptoresAlPagar   reciben solo la transición a Pagado (bodega)
     */
    public ProcesadorPedidos(Validador cadena, List<PedidoListener> suscriptoresGenerales,
                             List<PedidoListener> suscriptoresAlPagar) {
        this.cadena = Objects.requireNonNull(cadena, "cadena");
        this.suscriptoresGenerales = List.copyOf(suscriptoresGenerales);
        this.suscriptoresAlPagar = List.copyOf(suscriptoresAlPagar);
    }

    /**
     * Procesa un pedido recién creado (en estado Pendiente). Si la cadena lo aprueba, queda Pendiente
     * a la espera del pago; si lo rechaza, se registra el motivo exacto y el pedido pasa a Cancelado.
     */
    public ResultadoValidacion procesar(Pedido pedido) {
        registrar(pedido);
        ResultadoValidacion resultado = cadena.validar(pedido);
        if (!resultado.esAprobado()) {
            rechazos.add(new RegistroRechazo(pedido.getId(), resultado.motivo(), Instant.now()));
            pedido.cancelar();
        }
        return resultado;
    }

    public List<RegistroRechazo> rechazos() {
        return List.copyOf(rechazos);
    }

    /** Se conecta una sola vez por pedido, aunque se procese varias veces. */
    private void registrar(Pedido pedido) {
        registrados.computeIfAbsent(pedido.getId(), id -> suscribir(pedido));
    }

    private Boolean suscribir(Pedido pedido) {
        PublicadorEventos publicador = pedido.getPublicador();
        suscriptoresGenerales.forEach(publicador::suscribir);
        suscriptoresAlPagar.forEach(listener -> publicador.suscribirA(Pagado.class, listener));
        return Boolean.TRUE;
    }
}
