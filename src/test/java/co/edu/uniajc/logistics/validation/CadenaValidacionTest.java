package co.edu.uniajc.logistics.validation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import co.edu.uniajc.logistics.domain.Cliente;
import co.edu.uniajc.logistics.domain.Direccion;
import co.edu.uniajc.logistics.domain.ItemPedido;
import co.edu.uniajc.logistics.domain.Pedido;
import co.edu.uniajc.logistics.domain.exception.PedidoRechazadoException;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class CadenaValidacionTest {

    private final InventarioEnMemoria inventario = new InventarioEnMemoria().agregar("SKU-1", 10);

    private Pedido pedido(int cantidad, String precio, int pedidosPrevios, String pais) {
        return new Pedido(
                new Cliente("c1", "Ana", "ana@mail.com", pedidosPrevios),
                List.of(new ItemPedido("SKU-1", "Producto", cantidad, new BigDecimal(precio), 1.0)),
                new Direccion("Cra 1 # 2-3", "Ciudad", pais));
    }

    private Pedido pedidoValido() {
        return pedido(2, "50000", 1, "Colombia");
    }

    /** Eslabón de prueba que cuenta cuántas veces fue invocado. */
    private static class ValidadorEspia extends ValidadorBase {
        int invocaciones;

        @Override
        protected ResultadoValidacion evaluar(Pedido pedido) {
            invocaciones++;
            return ResultadoValidacion.aprobado();
        }
    }

    @Test
    void pedidoValidoAtraviesaLaCadenaCompleta() {
        ResultadoValidacion resultado = CadenaValidacionFactory.porDefecto(inventario).validar(pedidoValido());

        assertTrue(resultado.esAprobado());
    }

    @Test
    void stockInsuficienteRechazaConMotivoExacto() {
        ResultadoValidacion resultado =
                CadenaValidacionFactory.porDefecto(inventario).validar(pedido(15, "50000", 1, "Colombia"));

        assertFalse(resultado.esAprobado());
        assertEquals("Stock insuficiente para SKU-1: solicitado 15, disponible 10", resultado.motivo());
    }

    @Test
    void productoSinExistenciasSeRechaza() {
        ResultadoValidacion resultado =
                CadenaValidacionFactory.porDefecto(new InventarioEnMemoria()).validar(pedidoValido());

        assertFalse(resultado.esAprobado());
    }

    @Test
    void fraudeRechazaMontoAltoSinHistorial() {
        Pedido sospechoso = pedido(1, "3000000", 0, "Colombia");

        ResultadoValidacion resultado = CadenaValidacionFactory.porDefecto(inventario).validar(sospechoso);

        assertFalse(resultado.esAprobado());
        assertTrue(resultado.motivo().startsWith("Posible fraude"));
    }

    @Test
    void montoAltoConHistorialEsAprobado() {
        Pedido confiable = pedido(1, "3000000", 5, "Colombia");

        assertTrue(CadenaValidacionFactory.porDefecto(inventario).validar(confiable).esAprobado());
    }

    @Test
    void coberturaRechazaDestinoSinRuta() {
        ResultadoValidacion resultado =
                CadenaValidacionFactory.porDefecto(inventario).validar(pedido(1, "50000", 1, "Narnia"));

        assertFalse(resultado.esAprobado());
        assertEquals("Sin ruta logística hacia Narnia", resultado.motivo());
    }

    @Test
    void laCadenaSeDetieneEnElPrimerRechazo() {
        ValidadorEspia espia = new ValidadorEspia();
        Validador cadena = CadenaValidacionFactory.ensamblar(new ValidadorStock(inventario), espia);

        cadena.validar(pedido(99, "50000", 1, "Colombia")); // falla en Stock

        assertEquals(0, espia.invocaciones);
    }

    @Test
    void elOrdenDeLaCadenaEsConfigurable() {
        Pedido falloDoble = pedido(99, "50000", 1, "Narnia"); // falla Stock y Cobertura

        Validador stockPrimero = CadenaValidacionFactory.ensamblar(
                new ValidadorStock(inventario), new ValidadorCobertura());
        Validador coberturaPrimero = CadenaValidacionFactory.ensamblar(
                new ValidadorCobertura(), new ValidadorStock(inventario));

        assertTrue(stockPrimero.validar(falloDoble).motivo().startsWith("Stock insuficiente"));
        assertTrue(coberturaPrimero.validar(falloDoble).motivo().startsWith("Sin ruta"));
    }

    @Test
    void exigirAprobadoLanzaExcepcionDeDominioConElMotivo() {
        ResultadoValidacion resultado =
                CadenaValidacionFactory.porDefecto(inventario).validar(pedido(99, "50000", 1, "Colombia"));

        PedidoRechazadoException ex = assertThrows(PedidoRechazadoException.class, resultado::exigirAprobado);
        assertEquals(resultado.motivo(), ex.getMotivo());
    }

    @Test
    void principioAbiertoCerradoSePuedeAgregarUnValidadorSinModificarLosExistentes() {
        ValidadorBase soloPedidosPequenos = new ValidadorBase() {
            @Override
            public String nombre() {
                return "ValidadorTamano";
            }

            @Override
            protected ResultadoValidacion evaluar(Pedido pedido) {
                return rechazarSi(pedido.getItems().size() > 1, () -> "Máximo un tipo de producto");
            }
        };
        Pedido dosProductos = new Pedido(
                new Cliente("c1", "Ana", "ana@mail.com", 1),
                List.of(new ItemPedido("SKU-1", "A", 1, new BigDecimal("1000"), 1.0),
                        new ItemPedido("SKU-1", "B", 1, new BigDecimal("1000"), 1.0)),
                new Direccion("x", "y", "Colombia"));

        Validador cadena = CadenaValidacionFactory.ensamblar(
                new ValidadorStock(inventario), soloPedidosPequenos, new ValidadorCobertura());

        assertEquals("Máximo un tipo de producto", cadena.validar(dosProductos).motivo());
    }

    @Test
    void unaCadenaVaciaAprueba() {
        assertTrue(CadenaValidacionFactory.ensamblar().validar(pedidoValido()).esAprobado());
    }
}
