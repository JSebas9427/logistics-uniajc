package co.edu.uniajc.logistics.shipping;

import java.math.BigDecimal;

/** Retiro en punto: el cliente recoge el pedido, sin costo de envío. */
public class RetiroEnPunto implements EstrategiaEnvio {

    @Override
    public String nombre() {
        return "Retiro en punto";
    }

    @Override
    public BigDecimal calcularCosto(SolicitudEnvio solicitud) {
        return BigDecimal.ZERO.setScale(2);
    }

    @Override
    public int calcularDiasEstimados(SolicitudEnvio solicitud) {
        return 1;
    }
}
