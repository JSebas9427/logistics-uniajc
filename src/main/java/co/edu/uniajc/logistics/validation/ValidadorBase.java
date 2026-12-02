package co.edu.uniajc.logistics.validation;

import co.edu.uniajc.logistics.domain.Pedido;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * Template Method sobre la cadena: cada validador concreto solo implementa {@link #evaluar(Pedido)};
 * el encadenamiento (continuar o detenerse) lo resuelve el resultado.
 */
public abstract class ValidadorBase implements Validador {

    private Validador siguiente = FinDeCadena.INSTANCIA;

    @Override
    public String nombre() {
        return getClass().getSimpleName();
    }

    @Override
    public Validador setSiguiente(Validador siguiente) {
        this.siguiente = Objects.requireNonNull(siguiente, "siguiente");
        return siguiente;
    }

    @Override
    public final ResultadoValidacion validar(Pedido pedido) {
        return evaluar(pedido).encadenar(() -> siguiente.validar(pedido));
    }

    /** Regla propia del eslabón: devuelve aprobado o rechazado con el motivo exacto. */
    protected abstract ResultadoValidacion evaluar(Pedido pedido);

    protected ResultadoValidacion rechazar(String motivo) {
        return ResultadoValidacion.rechazado(nombre(), motivo);
    }

    protected ResultadoValidacion rechazarSi(boolean condicion, Supplier<String> motivo) {
        return condicion ? rechazar(motivo.get()) : ResultadoValidacion.aprobado();
    }
}
