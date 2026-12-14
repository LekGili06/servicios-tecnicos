package cl.duoc.taller;

import cl.duoc.taller.dao.ServicioDAOSQLite;
import cl.duoc.taller.db.ConexionBD;
import cl.duoc.taller.exception.PersistenciaException;
import cl.duoc.taller.exception.ValidacionException;
import cl.duoc.taller.model.Diagnostico;
import cl.duoc.taller.model.Reparacion;
import cl.duoc.taller.repository.ServicioRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;
import java.math.BigDecimal;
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
        Scene scene = new Scene(root, 1180, 660);
        scene.getStylesheets().add(App.class.getResource("view/estilos.css").toExternalForm());
        stage.setTitle("Servicios técnicos - Taller de bicicletas");
        stage.setScene(scene);
        stage.setMinWidth(980);
        stage.setMinHeight(560);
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
        repo.guardar(new Diagnostico("A-01", "Diagnóstico general de bicicleta", new BigDecimal("12000")));
        repo.guardar(new Diagnostico("A-02", "Revisión de frenos", new BigDecimal("8000")));
        repo.guardar(new Diagnostico("A-03", "Revisión de transmisión", new BigDecimal("9900")));
        repo.guardar(new Reparacion("B-01", "Cambio de cadena y piñones", new BigDecimal("8000")));
        repo.guardar(new Reparacion("B-02", "Centrado de ruedas", new BigDecimal("10500")));
        repo.guardar(new Reparacion("B-03", "Mantención de suspensión", new BigDecimal("14000")));
    }

    public static void main(String[] args) {
        launch(args);
    }
}
