package cl.duoc.taller;

import cl.duoc.taller.db.ConexionBD;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;

/** Punto de entrada de la aplicación JavaFX. */
public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        try {
            ConexionBD.inicializar();
        } catch (SQLException e) {
            new Alert(Alert.AlertType.ERROR, "No se pudo conectar a la base de datos:\n" + e.getMessage()).showAndWait();
            return;
        }
        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/servicios.fxml"));
        Parent root = loader.load();
        Scene scene = new Scene(root, 1050, 560);
        scene.getStylesheets().add(App.class.getResource("view/estilos.css").toExternalForm());
        stage.setTitle("Servicios técnicos - Taller");
        stage.setScene(scene);
        stage.setMinWidth(900);
        stage.setMinHeight(480);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
