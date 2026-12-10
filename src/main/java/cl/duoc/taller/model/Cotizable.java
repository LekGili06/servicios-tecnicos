package cl.duoc.taller.model;

import java.math.BigDecimal;

/**
 * Interfaz de comportamiento: todo servicio sabe entregar su resultado visible
 * (el texto que aparece en la columna "Resultado" de la tabla) y su monto base.
 * Cada subclase la implementa a su manera (polimorfismo).
 */
public interface Cotizable {

    /** Texto que se muestra en el listado, por ejemplo "$12.000 fijo" o "$8.000/h". */
    String obtenerResultado();

    /** Monto numérico asociado al servicio (precio fijo o tarifa por hora). */
    BigDecimal obtenerMonto();
}
