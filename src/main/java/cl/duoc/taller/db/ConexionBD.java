package cl.duoc.taller.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;
import java.sql.Statement;

/**
 * Centraliza la conexión a la base de datos SQLite.
 * Toda la aplicación obtiene sus conexiones desde aquí; cada DAO las cierra
 * con try-with-resources.
 */
public final class ConexionBD {

    /** Nombre del controlador JDBC (declarado explícitamente). */
    private static final String DRIVER = "org.sqlite.JDBC";

    /** Archivo de la base de datos; se crea en la carpeta desde donde se ejecuta la app. */
    private static String url = "jdbc:sqlite:servicios_tecnicos.db";

    private static final String DDL = """
            CREATE TABLE IF NOT EXISTS servicio_tecnico (
                id           INTEGER PRIMARY KEY AUTOINCREMENT,
                codigo       TEXT    NOT NULL UNIQUE,
                nombre       TEXT    NOT NULL,
                tipo         TEXT    NOT NULL CHECK (tipo IN ('DIAGNOSTICO','REPARACION')),
                precio_fijo  NUMERIC NULL CHECK (precio_fijo IS NULL OR precio_fijo > 0),
                tarifa_hora  NUMERIC NULL CHECK (tarifa_hora IS NULL OR tarifa_hora > 0),
                cliente_nombre   TEXT NULL,
                cliente_correo   TEXT NULL,
                cliente_telefono TEXT NULL,
                fecha_recepcion  TEXT NULL,  -- formato ISO yyyy-MM-dd
                CHECK ( (tipo = 'DIAGNOSTICO' AND precio_fijo IS NOT NULL AND tarifa_hora IS NULL)
                     OR (tipo = 'REPARACION'  AND tarifa_hora IS NOT NULL AND precio_fijo IS NULL) )
            )""";

    static {
        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError("No se encontró el controlador JDBC " + DRIVER);
        }
    }

    private ConexionBD() {
    }

    /** Permite apuntar a otra base (por ejemplo, en las pruebas). */
    public static void configurarUrl(String nuevaUrl) {
        url = nuevaUrl;
    }

    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(url);
    }

    /** Columnas agregadas después de la primera versión (recepción: cliente y fecha). */
    private static final String[] COLUMNAS_CLIENTE = {"cliente_nombre", "cliente_correo", "cliente_telefono", "fecha_recepcion"};

    /**
     * Crea la tabla si no existe. Si la base es de una versión anterior,
     * agrega las columnas del cliente que falten (migración simple con ALTER TABLE).
     */
    public static void inicializar() throws SQLException {
        try (Connection cn = obtenerConexion();
             Statement st = cn.createStatement()) {
            st.execute(DDL);

            Set<String> existentes = new HashSet<>();
            try (ResultSet rs = st.executeQuery("PRAGMA table_info(servicio_tecnico)")) {
                while (rs.next()) {
                    existentes.add(rs.getString("name"));
                }
            }
            for (String columna : COLUMNAS_CLIENTE) {
                if (!existentes.contains(columna)) {
                    st.execute("ALTER TABLE servicio_tecnico ADD COLUMN " + columna + " TEXT NULL");
                }
            }
        }
    }
}
