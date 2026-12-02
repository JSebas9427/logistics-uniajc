package co.edu.uniajc.logistics.validation;

import co.edu.uniajc.logistics.domain.Pedido;

/** Contrato del patrón Chain of Responsibility: un eslabón de la cadena de validación. */
public interface Validador {

    String nombre();

    /** Enlaza el siguiente eslabón y lo devuelve, para poder encadenar llamadas. */
    Validador setSiguiente(Validador siguiente);

    ResultadoValidacion validar(Pedido pedido);
}
