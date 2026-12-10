/**
 * Descriptor de módulo de la aplicación.
 * - javafx.controls / javafx.fxml: interfaz gráfica.
 * - java.sql: JDBC.
 * - org.xerial.sqlitejdbc: controlador JDBC de SQLite.
 */
module cl.duoc.taller {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.xerial.sqlitejdbc;

    // El FXMLLoader necesita acceso reflexivo al controlador.
    opens cl.duoc.taller.controller to javafx.fxml;

    exports cl.duoc.taller;
    exports cl.duoc.taller.model;
}
