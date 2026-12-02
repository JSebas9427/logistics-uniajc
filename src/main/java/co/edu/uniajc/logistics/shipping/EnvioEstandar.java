package co.edu.uniajc.logistics.shipping;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Estándar: tarifa base fija + costo por peso. */
public class EnvioEstandar implements EstrategiaEnvio {

    public static final BigDecimal TARIFA_BASE = new BigDecimal("8000");
    public static final BigDecimal COSTO_POR_KG = new BigDecimal("1500");
    private static final int DIAS = 5;

    private final BigDecimal tarifaBase;
    private final BigDecimal costoPorKg;

    public EnvioEstandar() {
        this(TARIFA_BASE, COSTO_POR_KG);
    }

    public EnvioEstandar(BigDecimal tarifaBase, BigDecimal costoPorKg) {
        this.tarifaBase = tarifaBase;
        this.costoPorKg = costoPorKg;
    }

    @Override
    public String nombre() {
        return "Estándar";
    }

    @Override
    public BigDecimal calcularCosto(SolicitudEnvio solicitud) {
        BigDecimal porPeso = costoPorKg.multiply(BigDecimal.valueOf(solicitud.pesoKg()));
        return tarifaBase.add(porPeso).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public int calcularDiasEstimados(SolicitudEnvio solicitud) {
        return DIAS;
    }
}
