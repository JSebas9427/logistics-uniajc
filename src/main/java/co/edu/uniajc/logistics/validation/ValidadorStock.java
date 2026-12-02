package co.edu.uniajc.logistics.validation;

import co.edu.uniajc.logistics.domain.Pedido;
import java.util.Objects;

/** Verifica que haya disponibilidad suficiente de cada producto del pedido. */
public class ValidadorStock extends ValidadorBase {

    private final Inventario inventario;

    public ValidadorStock(Inventario inventario) {
        this.inventario = Objects.requireNonNull(inventario, "inventario");
    }

    @Override
    protected ResultadoValidacion evaluar(Pedido pedido) {
        return pedido.getItems().stream()
                .filter(item -> inventario.disponible(item.sku()) < item.cantidad())
                .findFirst()
                .map(item -> rechazar("Stock insuficiente para " + item.sku() + ": solicitado "
                        + item.cantidad() + ", disponible " + inventario.disponible(item.sku())))
                .orElseGet(ResultadoValidacion::aprobado);
    }
}
