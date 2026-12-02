package co.edu.uniajc.logistics.validation;

import co.edu.uniajc.logistics.domain.Pedido;
import java.math.BigDecimal;
import java.util.Objects;

/** Rechaza pedidos cuyo monto supera un umbral sospechoso cuando el cliente no tiene historial previo. */
public class ValidadorFraude extends ValidadorBase {

    public static final BigDecimal UMBRAL_POR_DEFECTO = new BigDecimal("2000000");

    private final BigDecimal umbral;

    public ValidadorFraude() {
        this(UMBRAL_POR_DEFECTO);
    }

    public ValidadorFraude(BigDecimal umbral) {
        this.umbral = Objects.requireNonNull(umbral, "umbral");
    }

    @Override
    protected ResultadoValidacion evaluar(Pedido pedido) {
        BigDecimal monto = pedido.total();
        boolean sospechoso = monto.compareTo(umbral) > 0 && !pedido.getCliente().tieneHistorial();
        return rechazarSi(sospechoso, () -> "Posible fraude: monto " + monto.toPlainString()
                + " supera el umbral " + umbral.toPlainString() + " y el cliente no tiene historial previo");
    }
}
