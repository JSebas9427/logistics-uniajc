package co.edu.uniajc.logistics.validation;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

/** Arma cadenas configurables: el orden y los eslabones se eligen sin tocar el núcleo. */
public final class CadenaValidacionFactory {

    private CadenaValidacionFactory() {
    }

    /** Enlaza los validadores en el orden dado y devuelve el primero (o un fin de cadena si está vacía). */
    public static Validador ensamblar(List<? extends Validador> validadores) {
        Validador siguiente = FinDeCadena.INSTANCIA;
        for (int i = validadores.size() - 1; i >= 0; i--) {
            Validador actual = validadores.get(i);
            actual.setSiguiente(siguiente);
            siguiente = actual;
        }
        return siguiente;
    }

    public static Validador ensamblar(Validador... validadores) {
        return ensamblar(List.of(validadores));
    }

    /** Cadena estándar: Stock → Fraude → Cobertura. */
    public static Validador porDefecto(Inventario inventario) {
        return ensamblar(new ValidadorStock(inventario), new ValidadorFraude(), new ValidadorCobertura());
    }

    public static Validador porDefecto(Inventario inventario, BigDecimal umbralFraude, Set<String> paises) {
        return ensamblar(new ValidadorStock(inventario), new ValidadorFraude(umbralFraude),
                new ValidadorCobertura(paises));
    }
}
