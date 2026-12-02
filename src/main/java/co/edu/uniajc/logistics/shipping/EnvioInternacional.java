package co.edu.uniajc.logistics.shipping;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

/**
 * Internacional: tarifa por zona geográfica + recargo arancelario sobre el valor declarado.
 * La zona se resuelve con mapas (sin condicionales); un país desconocido cae en la zona RESTO.
 */
public class EnvioInternacional implements EstrategiaEnvio {

    public static final String ZONA_POR_DEFECTO = "RESTO";
    public static final BigDecimal ARANCEL = new BigDecimal("0.12");
    private static final int DIAS = 12;

    private static final Map<String, String> ZONA_POR_PAIS = Map.ofEntries(
            Map.entry("Estados Unidos", "NORTEAMERICA"),
            Map.entry("México", "NORTEAMERICA"),
            Map.entry("Canadá", "NORTEAMERICA"),
            Map.entry("Brasil", "SURAMERICA"),
            Map.entry("Argentina", "SURAMERICA"),
            Map.entry("Chile", "SURAMERICA"),
            Map.entry("Perú", "SURAMERICA"),
            Map.entry("España", "EUROPA"),
            Map.entry("Francia", "EUROPA"),
            Map.entry("Alemania", "EUROPA"),
            Map.entry("Italia", "EUROPA"));

    private static final Map<String, BigDecimal> TARIFA_POR_ZONA = Map.of(
            "NORTEAMERICA", new BigDecimal("60000"),
            "SURAMERICA", new BigDecimal("45000"),
            "EUROPA", new BigDecimal("90000"),
            ZONA_POR_DEFECTO, new BigDecimal("120000"));

    @Override
    public String nombre() {
        return "Internacional";
    }

    @Override
    public BigDecimal calcularCosto(SolicitudEnvio solicitud) {
        String zona = ZONA_POR_PAIS.getOrDefault(solicitud.paisDestino(), ZONA_POR_DEFECTO);
        BigDecimal recargo = solicitud.valorDeclarado().multiply(ARANCEL);
        return TARIFA_POR_ZONA.get(zona).add(recargo).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public int calcularDiasEstimados(SolicitudEnvio solicitud) {
        return DIAS;
    }
}
