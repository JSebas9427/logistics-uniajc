package co.edu.uniajc.logistics.validation;

import co.edu.uniajc.logistics.domain.Pedido;

/** Objeto nulo: cierra la cadena aprobando, así ningún eslabón necesita comprobar si hay "siguiente". */
final class FinDeCadena implements Validador {

    static final FinDeCadena INSTANCIA = new FinDeCadena();

    private FinDeCadena() {
    }

    @Override
    public String nombre() {
        return "FinDeCadena";
    }

    @Override
    public Validador setSiguiente(Validador siguiente) {
        return siguiente;
    }

    @Override
    public ResultadoValidacion validar(Pedido pedido) {
        return ResultadoValidacion.aprobado();
    }
}
