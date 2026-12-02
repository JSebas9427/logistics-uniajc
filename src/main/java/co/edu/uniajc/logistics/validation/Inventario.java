package co.edu.uniajc.logistics.validation;

/** Consulta de disponibilidad de productos (abstracción para poder simularla en pruebas). */
public interface Inventario {

    int disponible(String sku);
}
