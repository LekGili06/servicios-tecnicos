package cl.duoc.taller.repository;

import cl.duoc.taller.dao.ServicioDAO;
import cl.duoc.taller.exception.PersistenciaException;
import cl.duoc.taller.exception.ValidacionException;
import cl.duoc.taller.model.Diagnostico;
import cl.duoc.taller.model.Reparacion;
import cl.duoc.taller.model.ServicioTecnico;
import cl.duoc.taller.model.TipoServicio;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Capa intermedia entre el controlador y el DAO.
 * Aplica las reglas de negocio (validaciones) y ofrece las búsquedas.
 * Depende de la interfaz ServicioDAO (inyectada por constructor).
 */
public class ServicioRepository {

    private final ServicioDAO dao;

    public ServicioRepository(ServicioDAO dao) {
        this.dao = dao;
    }

    // ------------------------------------------------------------------ CRUD

    public List<ServicioTecnico> listar() throws PersistenciaException {
        return dao.listarTodos();
    }

    /** Inserta si id == 0, si no actualiza. Devuelve el servicio guardado. */
    public ServicioTecnico guardar(ServicioTecnico s) throws ValidacionException, PersistenciaException {
        validar(s);
        validarCodigoUnico(s);
        if (s.getId() == 0) {
            dao.insertar(s);
        } else {
            int filas = dao.actualizar(s);
            if (filas != 1) {
                throw new PersistenciaException("No se actualizó el servicio (filas afectadas: " + filas + ")");
            }
        }
        return s;
    }

    public void eliminar(long id) throws PersistenciaException {
        int filas = dao.eliminar(id);
        if (filas != 1) {
            throw new PersistenciaException("No se eliminó el servicio (filas afectadas: " + filas + ")");
        }
    }

    public Optional<ServicioTecnico> buscarPorCodigo(String codigo) throws PersistenciaException {
        return dao.buscarPorCodigo(codigo);
    }

    // ------------------------------------------------------------ Búsquedas
    // Sobrecarga funcional: misma operación "buscar" con distintos parámetros.

    /** Filtra por código o nombre (contiene, sin distinguir mayúsculas). */
    public List<ServicioTecnico> buscar(String texto) throws PersistenciaException {
        return buscar(texto, null);
    }

    /** Filtra por código o nombre y además por tipo (null = todos los tipos). */
    public List<ServicioTecnico> buscar(String texto, TipoServicio tipo) throws PersistenciaException {
        return filtrar(dao.listarTodos(), texto, tipo);
    }

    /** Filtro en memoria reutilizable (también lo usa el controlador al escribir). */
    public static List<ServicioTecnico> filtrar(List<ServicioTecnico> origen, String texto, TipoServicio tipo) {
        List<ServicioTecnico> resultado = new ArrayList<>();
        for (ServicioTecnico s : origen) {
            if (coincide(s, texto, tipo)) {
                resultado.add(s);
            }
        }
        return resultado;
    }

    /** ¿El servicio coincide con el texto (código o nombre) y con el tipo? */
    public static boolean coincide(ServicioTecnico s, String texto, TipoServicio tipo) {
        String criterio = texto == null ? "" : texto.trim().toLowerCase(Locale.ROOT);
        boolean coincideTexto = criterio.isEmpty()
                || s.getCodigo().toLowerCase(Locale.ROOT).contains(criterio)
                || s.getNombre().toLowerCase(Locale.ROOT).contains(criterio);
        boolean coincideTipo = tipo == null || s.getTipo() == tipo;
        return coincideTexto && coincideTipo;
    }

    // ----------------------------------------------------------- Validación

    /** Reglas de negocio: código y nombre obligatorios, montos positivos. */
    public void validar(ServicioTecnico s) throws ValidacionException {
        if (s == null) {
            throw new ValidacionException("No hay servicio para guardar.");
        }
        if (s.getCodigo() == null || s.getCodigo().isBlank()) {
            throw new ValidacionException("El código es obligatorio.");
        }
        if (s.getCodigo().trim().length() > 20) {
            throw new ValidacionException("El código no puede superar 20 caracteres.");
        }
        if (s.getNombre() == null || s.getNombre().isBlank()) {
            throw new ValidacionException("El nombre (texto descriptivo) es obligatorio.");
        }
        if (s instanceof Diagnostico d) {
            validarPositivo(d.getPrecioFijo(), "El precio fijo");
        } else if (s instanceof Reparacion r) {
            validarPositivo(r.getTarifaHora(), "La tarifa por hora");
        }
    }

    private void validarPositivo(BigDecimal valor, String campo) throws ValidacionException {
        if (valor == null) {
            throw new ValidacionException(campo + " es obligatorio.");
        }
        if (valor.signum() <= 0) {
            throw new ValidacionException(campo + " debe ser un número positivo.");
        }
    }

    private void validarCodigoUnico(ServicioTecnico s) throws ValidacionException, PersistenciaException {
        Optional<ServicioTecnico> existente = dao.buscarPorCodigo(s.getCodigo().trim());
        if (existente.isPresent() && existente.get().getId() != s.getId()) {
            throw new ValidacionException("Ya existe un servicio con el código " + s.getCodigo().trim() + ".");
        }
    }

    /**
     * Convierte el texto ingresado en un número positivo.
     * Acepta "12000", "12.000" o "12000,50". Lanza ValidacionException si no es válido.
     */
    public static BigDecimal parsearMonto(String texto, String campo) throws ValidacionException {
        if (texto == null || texto.isBlank()) {
            throw new ValidacionException(campo + " es obligatorio.");
        }
        String limpio = texto.trim().replace("$", "").replace(" ", "");
        if (limpio.contains(",")) {
            limpio = limpio.replace(".", "").replace(",", ".");
        } else if (limpio.matches("\\d{1,3}(\\.\\d{3})+")) {
            limpio = limpio.replace(".", "");
        }
        try {
            BigDecimal valor = new BigDecimal(limpio);
            if (valor.signum() <= 0) {
                throw new ValidacionException(campo + " debe ser un número positivo.");
            }
            return valor;
        } catch (NumberFormatException e) {
            throw new ValidacionException(campo + " debe ser un número válido.");
        }
    }
}
