package co.edu.uniajc.logistics.validation;

import co.edu.uniajc.logistics.domain.exception.PedidoRechazadoException;
import java.util.function.Supplier;

/**
 * Resultado de validar un pedido. Aprobado y Rechazado se comportan distinto por polimorfismo:
 * así la cadena no necesita condicionales para decidir si continúa o se detiene.
 */
public sealed interface ResultadoValidacion {

    boolean esAprobado();

    /** Motivo exacto del rechazo; vacío si fue aprobado. */
    String motivo();

    /** Aprobado continúa con el siguiente eslabón; Rechazado se detiene y devuelve este resultado. */
    ResultadoValidacion encadenar(Supplier<ResultadoValidacion> siguiente);

    /** Aprobado no hace nada; Rechazado lanza PedidoRechazadoException con el motivo. */
    void exigirAprobado();

    static ResultadoValidacion aprobado() {
        return new Aprobado();
    }

    static ResultadoValidacion rechazado(String validador, String motivo) {
        return new Rechazado(validador, motivo);
    }

    record Aprobado() implements ResultadoValidacion {

        @Override
        public boolean esAprobado() {
            return true;
        }

        @Override
        public String motivo() {
            return "";
        }

        @Override
        public ResultadoValidacion encadenar(Supplier<ResultadoValidacion> siguiente) {
            return siguiente.get();
        }

        @Override
        public void exigirAprobado() {
            // Aprobado: nada que hacer.
        }
    }

    record Rechazado(String validador, String motivo) implements ResultadoValidacion {

        @Override
        public boolean esAprobado() {
            return false;
        }

        @Override
        public ResultadoValidacion encadenar(Supplier<ResultadoValidacion> siguiente) {
            return this;
        }

        @Override
        public void exigirAprobado() {
            throw new PedidoRechazadoException(motivo);
        }
    }
}
