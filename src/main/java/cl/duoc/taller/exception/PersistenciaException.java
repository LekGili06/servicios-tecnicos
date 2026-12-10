package cl.duoc.taller.exception;

/**
 * Excepción específica de la capa de datos. Envuelve la SQLException
 * para que el controlador no dependa de JDBC.
 */
public class PersistenciaException extends Exception {

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }
}
