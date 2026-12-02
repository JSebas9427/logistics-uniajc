package co.edu.uniajc.logistics.shipping;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import co.edu.uniajc.logistics.domain.Cliente;
import co.edu.uniajc.logistics.domain.Direccion;
import co.edu.uniajc.logistics.domain.ItemPedido;
import co.edu.uniajc.logistics.domain.Pedido;
import co.edu.uniajc.logistics.domain.exception.TransicionInvalidaException;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class EstrategiaEnvioTest {

    private Pedido pedido(String pais) {
        return new Pedido(
                new Cliente("c1", "Ana", "ana@mail.com", 1),
                List.of(new ItemPedido("SKU-1", "Producto", 2, new BigDecimal("50000"), 1.0)),
                new Direccion("Cra 1 # 2-3", "Ciudad", pais));
    }

    private void assertValor(String esperado, BigDecimal real) {
        assertEquals(0, new BigDecimal(esperado).compareTo(real), "esperado " + esperado + " pero fue " + real);
    }

    @Test
    void estandarCobraBaseMasPeso() {
        // 8000 + 1500 * 2 kg
        assertValor("11000", pedido("Colombia").costoEnvio());
    }

    @Test
    void expressAplicaFactorYPrioridad() {
        Pedido p = pedido("Colombia");
        p.setEstrategiaEnvio(new EnvioExpress());
        // 8000 * 1.8 + 5000
        assertValor("19400", p.costoEnvio());
    }

    @Test
    void internacionalCobraZonaMasArancel() {
        Pedido p = pedido("España");
        p.setEstrategiaEnvio(new EnvioInternacional());
        // Europa 90000 + 12% de 100000
        assertValor("102000", p.costoEnvio());
    }

    @Test
    void internacionalUsaZonaPorDefectoParaPaisDesconocido() {
        Pedido p = pedido("Japón");
        p.setEstrategiaEnvio(new EnvioInternacional());
        // Resto 120000 + 12000
        assertValor("132000", p.costoEnvio());
    }

    @Test
    void retiroEnPuntoNoTieneCosto() {
        Pedido p = pedido("Colombia");
        p.setEstrategiaEnvio(new RetiroEnPunto());
        assertValor("0", p.costoEnvio());
    }

    @Test
    void cambiarLaEstrategiaRecalculaElTotal() {
        Pedido p = pedido("Colombia");
        assertValor("111000", p.total()); // 100000 + 11000

        p.setEstrategiaEnvio(new EnvioExpress());
        assertValor("119400", p.total()); // 100000 + 19400
        assertEquals("Express", p.getEstrategiaEnvio().nombre());
    }

    @Test
    void elTotalIncluyeElDescuento() {
        Pedido p = pedido("Colombia");
        p.setDescuento(new BigDecimal("5000"));
        assertValor("106000", p.total()); // 100000 - 5000 + 11000
    }

    @Test
    void noSePuedeCambiarElEnvioDespuesDelPago() {
        Pedido p = pedido("Colombia");
        p.pagar();

        assertThrows(TransicionInvalidaException.class, () -> p.setEstrategiaEnvio(new EnvioExpress()));
        assertEquals("Estándar", p.getEstrategiaEnvio().nombre());
    }

    @Test
    void principioAbiertoCerradoSePuedeAgregarUnaEstrategiaSinModificarCodigoExistente() {
        // Estrategia nueva definida solo aquí: no se tocó Pedido ni ninguna estrategia existente.
        EstrategiaEnvio dron = new EstrategiaEnvio() {
            @Override
            public String nombre() {
                return "Dron";
            }

            @Override
            public BigDecimal calcularCosto(SolicitudEnvio solicitud) {
                return new BigDecimal("30000");
            }

            @Override
            public int calcularDiasEstimados(SolicitudEnvio solicitud) {
                return 1;
            }
        };

        Pedido p = pedido("Colombia");
        p.setEstrategiaEnvio(dron);

        assertSame(dron, p.getEstrategiaEnvio());
        assertValor("130000", p.total());
        assertEquals(1, p.diasEstimadosEnvio());
    }
}
