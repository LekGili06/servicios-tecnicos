package cl.duoc.taller.model;

/**
 * Tipos de servicio. El valor se guarda en la columna "tipo" de la tabla
 * para poder reconstruir la subclase correcta al leer desde la base de datos.
 */
public enum TipoServicio {
    DIAGNOSTICO("Diagnostico"),
    REPARACION("Reparacion");

    private final String etiqueta;

    TipoServicio(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    /** Convierte el texto guardado en la BD al enum. Lanza IllegalArgumentException si no existe. */
    public static TipoServicio desdeTexto(String texto) {
        for (TipoServicio t : values()) {
            if (t.name().equalsIgnoreCase(texto) || t.etiqueta.equalsIgnoreCase(texto)) {
                return t;
            }
        }
        throw new IllegalArgumentException("Tipo de servicio desconocido: " + texto);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
