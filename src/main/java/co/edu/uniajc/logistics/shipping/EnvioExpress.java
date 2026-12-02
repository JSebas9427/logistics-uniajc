package co.edu.uniajc.logistics.shipping;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Express: tarifa base × 1,8 + cargo por prioridad de despacho. */
public class EnvioExpress implements EstrategiaEnvio {

    public static final BigDecimal TARIFA_BASE = new BigDecimal("8000");
    public static final BigDecimal PRIORIDAD_DESPACHO = new BigDecimal("5000");
    private static final BigDecimal FACTOR = new BigDecimal("1.8");
    private static final int DIAS = 2;

    private final BigDecimal tarifaBase;
    private final BigDecimal prioridadDespacho;

    public EnvioExpress() {
        this(TARIFA_BASE, PRIORIDAD_DESPACHO);
    }

    public EnvioExpress(BigDecimal tarifaBase, BigDecimal prioridadDespacho) {
        this.tarifaBase = tarifaBase;
        this.prioridadDespacho = prioridadDespacho;
    }

    @Override
    public String nombre() {
        return "Express";
    }

    @Override
    public BigDecimal calcularCosto(SolicitudEnvio solicitud) {
        return tarifaBase.multiply(FACTOR).add(prioridadDespacho).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public int calcularDiasEstimados(SolicitudEnvio solicitud) {
        return DIAS;
    }
}
