package cl.duoc.taller;

import cl.duoc.taller.dao.ServicioDAOSQLite;
import cl.duoc.taller.db.ConexionBD;
import cl.duoc.taller.exception.PersistenciaException;
import cl.duoc.taller.exception.ValidacionException;
import cl.duoc.taller.model.Diagnostico;
import cl.duoc.taller.model.Reparacion;
import cl.duoc.taller.model.ServicioTecnico;
import cl.duoc.taller.model.TipoServicio;
import cl.duoc.taller.repository.ServicioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Prueba el CRUD completo contra una base SQLite temporal. */
class ServicioRepositoryTest {

    @TempDir
    Path carpeta;

    private ServicioRepository repo;

    @BeforeEach
    void preparar() throws Exception {
        ConexionBD.configurarUrl("jdbc:sqlite:" + carpeta.resolve("test.db"));
        ConexionBD.inicializar();
        repo = new ServicioRepository(new ServicioDAOSQLite());
    }

    @Test
    void crudCompletoReconstruyeSubclases() throws Exception {
        Diagnostico d = new Diagnostico("A-01", "Ejemplo A", new BigDecimal("12000"));
        Reparacion r = new Reparacion("B-02", "Ejemplo B", new BigDecimal("8000"));
        repo.guardar(d);
        repo.guardar(r);

        List<ServicioTecnico> todos = repo.listar();
        assertEquals(2, todos.size());
        assertInstanceOf(Diagnostico.class, todos.get(0));
        assertInstanceOf(Reparacion.class, todos.get(1));
        assertEquals("$12.000 fijo", todos.get(0).obtenerResultado());
        assertEquals("$8.000/h", todos.get(1).obtenerResultado());

        r.setTarifaHora(new BigDecimal("9500"));
        repo.guardar(r);
        assertEquals("$9.500/h", repo.buscarPorCodigo("b-02").orElseThrow().obtenerResultado());

        repo.eliminar(d.getId());
        assertEquals(1, repo.listar().size());
        assertThrows(PersistenciaException.class, () -> repo.eliminar(d.getId()));
    }

    @Test
    void busquedaSobrecargada() throws Exception {
        repo.guardar(new Diagnostico("A-01", "Revision de frenos", new BigDecimal("12000")));
        repo.guardar(new Reparacion("B-02", "Reparacion de frenos", new BigDecimal("8000")));
        assertEquals(2, repo.buscar("frenos").size());
        assertEquals(1, repo.buscar("frenos", TipoServicio.REPARACION).size());
        assertEquals(1, repo.buscar("a-01").size());
    }

    @Test
    void validaciones() throws Exception {
        assertThrows(ValidacionException.class,
                () -> repo.guardar(new Diagnostico(" ", "X", new BigDecimal("1"))));
        assertThrows(ValidacionException.class,
                () -> repo.guardar(new Diagnostico("A", "", new BigDecimal("1"))));
        assertThrows(ValidacionException.class,
                () -> repo.guardar(new Reparacion("A", "X", new BigDecimal("-5"))));
        assertThrows(ValidacionException.class,
                () -> repo.guardar(new Reparacion("A", "X", BigDecimal.ZERO)));
        repo.guardar(new Diagnostico("A-01", "X", new BigDecimal("100")));
        assertThrows(ValidacionException.class,
                () -> repo.guardar(new Reparacion("A-01", "Y", new BigDecimal("100"))));

        assertEquals(new BigDecimal("12000"), ServicioRepository.parsearMonto("12.000", "M"));
        assertEquals(new BigDecimal("8000.5"), ServicioRepository.parsearMonto("8000,5", "M"));
        assertThrows(ValidacionException.class, () -> ServicioRepository.parsearMonto("abc", "M"));
        assertThrows(ValidacionException.class, () -> ServicioRepository.parsearMonto("0", "M"));
    }
}
