package co.edu.uniajc.logistics.domain;

import co.edu.uniajc.logistics.events.EventoPedido;
import co.edu.uniajc.logistics.events.PublicadorEventos;
import co.edu.uniajc.logistics.shipping.EnvioEstandar;
import co.edu.uniajc.logistics.shipping.EstrategiaEnvio;
import co.edu.uniajc.logistics.shipping.SolicitudEnvio;
import co.edu.uniajc.logistics.state.EstadoPedido;
import co.edu.uniajc.logistics.state.Pendiente;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Entidad central del motor. En las fases siguientes se le agregan:
 * estado (State), estrategia de envío (Strategy) y publicación de eventos (Observer).
 */
public class Pedido {

    private final String id;
    private final Cliente cliente;
    private final List<ItemPedido> items;
    private Direccion direccionEntrega;
    private BigDecimal descuento = BigDecimal.ZERO;
    private EstadoPedido estado = Pendiente.INSTANCIA;
    private EstrategiaEnvio estrategiaEnvio;
    private final PublicadorEventos publicador = new PublicadorEventos();

    /** Por defecto el pedido usa envío estándar. */
    public Pedido(Cliente cliente, List<ItemPedido> items, Direccion direccionEntrega) {
        this(cliente, items, direccionEntrega, new EnvioEstandar());
    }

    public Pedido(Cliente cliente, List<ItemPedido> items, Direccion direccionEntrega,
                  EstrategiaEnvio estrategiaEnvio) {
        this.estrategiaEnvio = Objects.requireNonNull(estrategiaEnvio, "estrategiaEnvio");
        this.id = UUID.randomUUID().toString();
        this.cliente = Objects.requireNonNull(cliente, "cliente");
        this.items = List.copyOf(Objects.requireNonNull(items, "items"));
        this.direccionEntrega = Objects.requireNonNull(direccionEntrega, "direccionEntrega");
        if (this.items.isEmpty()) {
            throw new IllegalArgumentException("El pedido debe tener al menos un ítem");
        }
    }

    public String getId() {
        return id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public List<ItemPedido> getItems() {
        return items;
    }

    public Direccion getDireccionEntrega() {
        return direccionEntrega;
    }

    /** Solo se permite antes del envío (lo decide el estado). */
    public void setDireccionEntrega(Direccion direccionEntrega) {
        estado.autorizarModificacion();
        this.direccionEntrega = Objects.requireNonNull(direccionEntrega, "direccionEntrega");
    }

    public BigDecimal getDescuento() {
        return descuento;
    }

    /** Solo se permite antes del envío (lo decide el estado). */
    public void setDescuento(BigDecimal descuento) {
        estado.autorizarModificacion();
        this.descuento = Objects.requireNonNull(descuento, "descuento");
    }

    /** Punto de suscripción para los observadores de este pedido. */
    public PublicadorEventos getPublicador() {
        return publicador;
    }

    public EstrategiaEnvio getEstrategiaEnvio() {
        return estrategiaEnvio;
    }

    /** Cambia la modalidad de envío en tiempo de ejecución; el estado solo lo autoriza antes del pago. */
    public void setEstrategiaEnvio(EstrategiaEnvio estrategiaEnvio) {
        estado.autorizarCambioEnvio();
        this.estrategiaEnvio = Objects.requireNonNull(estrategiaEnvio, "estrategiaEnvio");
    }

    public BigDecimal costoEnvio() {
        return estrategiaEnvio.calcularCosto(solicitudEnvio());
    }

    public int diasEstimadosEnvio() {
        return estrategiaEnvio.calcularDiasEstimados(solicitudEnvio());
    }

    /** Total = subtotal - descuento + envío. Se calcula al consultarlo, así siempre está actualizado. */
    public BigDecimal total() {
        return subtotal().subtract(descuento).add(costoEnvio());
    }

    private SolicitudEnvio solicitudEnvio() {
        return new SolicitudEnvio(pesoTotalKg(), subtotal(), direccionEntrega.pais());
    }

    public EstadoPedido getEstado() {
        return estado;
    }

    public void pagar() {
        transicionar(estado.pagar());
    }

    public void preparar() {
        transicionar(estado.preparar());
    }

    public void enviar() {
        transicionar(estado.enviar());
    }

    public void entregar() {
        transicionar(estado.entregar());
    }

    public void cancelar() {
        transicionar(estado.cancelar());
    }

    /** El estado ya validó la transición (si era inválida lanzó excepción); aquí se aplica y se notifica. */
    private void transicionar(EstadoPedido nuevo) {
        EstadoPedido anterior = this.estado;
        this.estado = nuevo;
        publicador.publicar(new EventoPedido(id, cliente.email(), anterior, nuevo, Instant.now()));
    }

    /** Suma de los subtotales de los ítems, sin descuento ni envío. */
    public BigDecimal subtotal() {
        return items.stream().map(ItemPedido::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public double pesoTotalKg() {
        return items.stream().mapToDouble(ItemPedido::pesoTotalKg).sum();
    }
}
