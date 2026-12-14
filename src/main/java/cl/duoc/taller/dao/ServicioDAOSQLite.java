package cl.duoc.taller.dao;

import cl.duoc.taller.db.ConexionBD;
import cl.duoc.taller.exception.PersistenciaException;
import cl.duoc.taller.model.Diagnostico;
import cl.duoc.taller.model.Reparacion;
import cl.duoc.taller.model.ServicioTecnico;
import cl.duoc.taller.model.TipoServicio;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación JDBC para SQLite. Estrategia "una sola tabla":
 * columnas comunes + columna tipo + columnas específicas opcionales.
 * Todas las consultas están parametrizadas (PreparedStatement) y los
 * recursos se cierran con try-with-resources.
 */
public class ServicioDAOSQLite implements ServicioDAO {

    private static final String SQL_INSERT =
            "INSERT INTO servicio_tecnico (codigo, nombre, tipo, precio_fijo, tarifa_hora, cliente_nombre, cliente_correo, cliente_telefono, fecha_recepcion) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_UPDATE =
            "UPDATE servicio_tecnico SET codigo = ?, nombre = ?, tipo = ?, precio_fijo = ?, tarifa_hora = ?, "
            + "cliente_nombre = ?, cliente_correo = ?, cliente_telefono = ?, fecha_recepcion = ? WHERE id = ?";
    private static final String SQL_DELETE =
            "DELETE FROM servicio_tecnico WHERE id = ?";
    private static final String SQL_SELECT_ALL =
            "SELECT id, codigo, nombre, tipo, precio_fijo, tarifa_hora, cliente_nombre, cliente_correo, cliente_telefono, fecha_recepcion FROM servicio_tecnico ORDER BY codigo";
    private static final String SQL_SELECT_ID =
            "SELECT id, codigo, nombre, tipo, precio_fijo, tarifa_hora, cliente_nombre, cliente_correo, cliente_telefono, fecha_recepcion FROM servicio_tecnico WHERE id = ?";
    private static final String SQL_SELECT_CODIGO =
            "SELECT id, codigo, nombre, tipo, precio_fijo, tarifa_hora, cliente_nombre, cliente_correo, cliente_telefono, fecha_recepcion FROM servicio_tecnico WHERE UPPER(codigo) = UPPER(?)";

    @Override
    public long insertar(ServicioTecnico s) throws PersistenciaException {
        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            cargarParametros(ps, s);
            int filas = ps.executeUpdate();
            if (filas != 1) {
                throw new PersistenciaException("No se insertó el servicio (filas afectadas: " + filas + ")");
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    long id = keys.getLong(1);
                    s.setId(id);
                    return id;
                }
            }
            throw new PersistenciaException("No se obtuvo el id generado");
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar el servicio: " + e.getMessage(), e);
        }
    }

    @Override
    public int actualizar(ServicioTecnico s) throws PersistenciaException {
        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(SQL_UPDATE)) {
            cargarParametros(ps, s);
            ps.setLong(10, s.getId());
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el servicio: " + e.getMessage(), e);
        }
    }

    @Override
    public int eliminar(long id) throws PersistenciaException {
        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(SQL_DELETE)) {
            ps.setLong(1, id);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el servicio: " + e.getMessage(), e);
        }
    }

    @Override
    public List<ServicioTecnico> listarTodos() throws PersistenciaException {
        List<ServicioTecnico> lista = new ArrayList<>();
        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(SQL_SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los servicios: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<ServicioTecnico> buscarPorId(long id) throws PersistenciaException {
        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(SQL_SELECT_ID)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar por id: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<ServicioTecnico> buscarPorCodigo(String codigo) throws PersistenciaException {
        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement(SQL_SELECT_CODIGO)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar por código: " + e.getMessage(), e);
        }
    }

    /** Parámetros 1..9 comunes a INSERT y UPDATE. La columna de monto que no aplica queda NULL. */
    private void cargarParametros(PreparedStatement ps, ServicioTecnico s) throws SQLException {
        ps.setString(1, s.getCodigo());
        ps.setString(2, s.getNombre());
        ps.setString(3, s.getTipo().name());
        if (s instanceof Diagnostico d) {
            ps.setBigDecimal(4, d.getPrecioFijo());
            ps.setNull(5, Types.NUMERIC);
        } else if (s instanceof Reparacion r) {
            ps.setNull(4, Types.NUMERIC);
            ps.setBigDecimal(5, r.getTarifaHora());
        } else {
            throw new SQLException("Subtipo de servicio no soportado: " + s.getClass().getSimpleName());
        }
        ps.setString(6, s.getClienteNombre());
        ps.setString(7, s.getClienteCorreo());
        ps.setString(8, s.getClienteTelefono());
        ps.setString(9, s.getFechaRecepcion() == null ? null : s.getFechaRecepcion().toString());
    }

    /** Usa la columna tipo para reconstruir la subclase correcta. */
    private ServicioTecnico mapear(ResultSet rs) throws SQLException {
        long id = rs.getLong("id");
        String codigo = rs.getString("codigo");
        String nombre = rs.getString("nombre");
        TipoServicio tipo = TipoServicio.desdeTexto(rs.getString("tipo"));
        ServicioTecnico s = switch (tipo) {
            case DIAGNOSTICO -> new Diagnostico(id, codigo, nombre, leerDecimal(rs, "precio_fijo"));
            case REPARACION -> new Reparacion(id, codigo, nombre, leerDecimal(rs, "tarifa_hora"));
        };
        s.setCliente(rs.getString("cliente_nombre"), rs.getString("cliente_correo"), rs.getString("cliente_telefono"));
        String fecha = rs.getString("fecha_recepcion");
        s.setFechaRecepcion(fecha == null ? null : LocalDate.parse(fecha));
        return s;
    }

    /** SQLite guarda NUMERIC como entero o real; se lee como texto para no perder precisión. */
    private BigDecimal leerDecimal(ResultSet rs, String columna) throws SQLException {
        String valor = rs.getString(columna);
        return valor == null ? null : new BigDecimal(valor).stripTrailingZeros();
    }
}
