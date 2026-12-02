package co.edu.uniajc.logistics.validation;

import java.util.HashMap;
import java.util.Map;

/** Inventario simulado en memoria. Un SKU desconocido tiene disponibilidad cero. */
public class InventarioEnMemoria implements Inventario {

    private final Map<String, Integer> existencias = new HashMap<>();

    public InventarioEnMemoria agregar(String sku, int cantidad) {
        existencias.merge(sku, cantidad, Integer::sum);
        return this;
    }

    @Override
    public int disponible(String sku) {
        return existencias.getOrDefault(sku, 0);
    }
}
