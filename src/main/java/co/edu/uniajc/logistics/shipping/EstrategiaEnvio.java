package co.edu.uniajc.logistics.shipping;

import java.math.BigDecimal;

/** Contrato del patrón Strategy: cada modalidad de envío define su costo y su tiempo. */
public interface EstrategiaEnvio {

    String nombre();

    BigDecimal calcularCosto(SolicitudEnvio solicitud);

    int calcularDiasEstimados(SolicitudEnvio solicitud);
}
