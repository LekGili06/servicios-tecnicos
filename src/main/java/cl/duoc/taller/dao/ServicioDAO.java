package cl.duoc.taller.dao;

import cl.duoc.taller.exception.PersistenciaException;
import cl.duoc.taller.model.ServicioTecnico;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de acceso a datos. El Repository depende de esta interfaz,
 * no de la implementación concreta (SQLite), así se podría cambiar de motor
 * sin tocar el resto de la aplicación.
 */
public interface ServicioDAO {

    /** Inserta y devuelve el id generado. */
    long insertar(ServicioTecnico servicio) throws PersistenciaException;

    /** Actualiza y devuelve las filas afectadas. */
    int actualizar(ServicioTecnico servicio) throws PersistenciaException;

    /** Elimina por id y devuelve las filas afectadas. */
    int eliminar(long id) throws PersistenciaException;

    List<ServicioTecnico> listarTodos() throws PersistenciaException;

    Optional<ServicioTecnico> buscarPorId(long id) throws PersistenciaException;

    Optional<ServicioTecnico> buscarPorCodigo(String codigo) throws PersistenciaException;
}
