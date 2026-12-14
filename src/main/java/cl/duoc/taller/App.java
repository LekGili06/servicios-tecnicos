package cl.duoc.taller;

import cl.duoc.taller.dao.ServicioDAOSQLite;
import cl.duoc.taller.db.ConexionBD;
import cl.duoc.taller.exception.PersistenciaException;
import cl.duoc.taller.exception.ValidacionException;
import cl.duoc.taller.model.Diagnostico;
import cl.duoc.taller.model.Reparacion;
import cl.duoc.taller.model.ServicioTecnico;
import cl.duoc.taller.repository.ServicioRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.sql.SQLException;

/** Punto de entrada de la aplicación JavaFX. */
public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        try {
            ConexionBD.inicializar();
            cargarDatosDeEjemplo();
        } catch (SQLException | PersistenciaException | ValidacionException e) {
            new Alert(Alert.AlertType.ERROR, "No se pudo conectar a la base de datos:\n" + e.getMessage()).showAndWait();
            return;
        }
        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/servicios.fxml"));
        Parent root = loader.load();
        Scene scene = new Scene(root, 1240, 760);
        scene.getStylesheets().add(App.class.getResource("view/estilos.css").toExternalForm());
        stage.setTitle("Servicios técnicos - Taller de bicicletas");
        stage.setScene(scene);
        stage.setMinWidth(980);
        stage.setMinHeight(680);
        stage.show();
    }

    /**
     * Si la base está vacía (primera ejecución), agrega servicios de ejemplo del taller de bicicletas.
     * Pasan por el Repository, así que también se validan.
     */
    private void cargarDatosDeEjemplo() throws PersistenciaException, ValidacionException {
        ServicioRepository repo = new ServicioRepository(new ServicioDAOSQLite());
        if (!repo.listar().isEmpty()) {
            return;
        }
        guardarEjemplo(repo, new Diagnostico("A-01", "Diagnóstico general de bicicleta", new BigDecimal("12000")), "Camila Rojas", "camila.rojas@correo.cl", "+56 9 8123 4567");
        guardarEjemplo(repo, new Diagnostico("A-02", "Revisión de frenos", new BigDecimal("8000")), "Diego Muñoz", "diego.munoz@correo.cl", "+56 9 7234 5678");
        guardarEjemplo(repo, new Diagnostico("A-03", "Revisión de transmisión", new BigDecimal("9900")), "Valentina Soto", "vale.soto@correo.cl", "+56 9 6345 6789");
        guardarEjemplo(repo, new Reparacion("B-01", "Cambio de cadena y piñones", new BigDecimal("8000")), "Matías González", "matias.g@correo.cl", "+56 9 5456 7890");
        guardarEjemplo(repo, new Reparacion("B-02", "Centrado de ruedas", new BigDecimal("10500")), "Fernanda Díaz", "fer.diaz@correo.cl", "+56 9 4567 8901");
        guardarEjemplo(repo, new Reparacion("B-03", "Mantención de suspensión", new BigDecimal("14000")), "Joaquín Pérez", "joaquin.perez@correo.cl", "+56 9 3678 9012");
    }

    private int diasAtras = 0;

    private void guardarEjemplo(ServicioRepository repo, ServicioTecnico s, String cliente, String correo, String telefono)
            throws PersistenciaException, ValidacionException {
        s.setCliente(cliente, correo, telefono);
        s.setFechaRecepcion(LocalDate.now().minusDays(diasAtras++));
        repo.guardar(s);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
