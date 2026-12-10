package cl.duoc.taller.exception;

/**
 * Excepción específica para errores de reglas de negocio
 * (código vacío, nombre vacío, número no positivo, código duplicado...).
 * Es checked: quien llama está obligado a manejarla.
 */
public class ValidacionException extends Exception {

    public ValidacionException(String mensaje) {
        super(mensaje);
    }
}
