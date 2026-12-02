package co.edu.uniajc.logistics.validation;

import co.edu.uniajc.logistics.domain.Pedido;
import java.util.Objects;
import java.util.Set;

/** Comprueba que exista ruta logística hacia el país de destino. */
public class ValidadorCobertura extends ValidadorBase {

    public static final Set<String> PAISES_POR_DEFECTO = Set.of(
            "Colombia", "Estados Unidos", "México", "Canadá", "Brasil", "Argentina",
            "Chile", "Perú", "España", "Francia", "Alemania", "Italia");

    private final Set<String> paisesConCobertura;

    public ValidadorCobertura() {
        this(PAISES_POR_DEFECTO);
    }

    public ValidadorCobertura(Set<String> paisesConCobertura) {
        this.paisesConCobertura = Set.copyOf(Objects.requireNonNull(paisesConCobertura, "paisesConCobertura"));
    }

    @Override
    protected ResultadoValidacion evaluar(Pedido pedido) {
        String pais = pedido.getDireccionEntrega().pais();
        return rechazarSi(!paisesConCobertura.contains(pais), () -> "Sin ruta logística hacia " + pais);
    }
}
