package cl.duoc.taller.controller;

import cl.duoc.taller.dao.ServicioDAOSQLite;
import cl.duoc.taller.exception.PersistenciaException;
import cl.duoc.taller.exception.ValidacionException;
import cl.duoc.taller.model.Diagnostico;
import cl.duoc.taller.model.Reparacion;
import cl.duoc.taller.model.ServicioTecnico;
import cl.duoc.taller.model.TipoServicio;
import cl.duoc.taller.repository.ServicioRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;


/**
 * Controlador de la única pantalla (servicios.fxml).
 * Solo conversa con el Repository; nunca con JDBC directamente.
 */
public class ServicioController {

    // --- Buscador
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;

    // --- Tabla
    @FXML private TableView<ServicioTecnico> tablaServicios;
    @FXML private TableColumn<ServicioTecnico, String> colCodigo;
    @FXML private TableColumn<ServicioTecnico, String> colNombre;
    @FXML private TableColumn<ServicioTecnico, String> colTipo;
    @FXML private TableColumn<ServicioTecnico, String> colResultado;
    @FXML private TableColumn<ServicioTecnico, String> colCliente;

    @FXML private TableColumn<ServicioTecnico, String> colRecepcion;
    @FXML private DatePicker dpFechaRecepcion;
    @FXML private TextField txtClienteNombre;
    @FXML private TextField txtClienteCorreo;
    @FXML private TextField txtClienteTelefono;
    @FXML private Label lblTotal;

    // --- Formulario
    @FXML private Label lblModo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private ComboBox<TipoServicio> cmbTipo;
    @FXML private VBox panelDiagnostico;
    @FXML private TextField txtPrecioFijo;
    @FXML private VBox panelReparacion;
    @FXML private TextField txtTarifaHora;
    @FXML private Button btnEliminar;
    @FXML private Label lblMensaje;

    // --- Confirmación de eliminación (en la misma vista)
    @FXML private HBox panelConfirmacion;
    @FXML private Label lblConfirmacion;

    private static final String FILTRO_TODOS = "Todos";
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private final ServicioRepository repository = new ServicioRepository(new ServicioDAOSQLite());
    private final ObservableList<ServicioTecnico> servicios = FXCollections.observableArrayList();
    private FilteredList<ServicioTecnico> filtrados;

    /** Servicio en edición (null = registro nuevo). */
    private ServicioTecnico seleccionado;

    @FXML
    private void initialize() {
        // Columnas: lambdas en vez de PropertyValueFactory (no requiere reflexión).
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo().getEtiqueta()));
        // Polimorfismo: cada subtipo entrega su propio resultado.
        colResultado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().obtenerResultado()));
        colRecepcion.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getFechaRecepcion() == null ? "—" : c.getValue().getFechaRecepcion().format(FECHA)));
        dpFechaRecepcion.setPromptText("dd-MM-aaaa");
        dpFechaRecepcion.setConverter(new javafx.util.converter.LocalDateStringConverter(FECHA, FECHA));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getClienteNombre() == null ? "—" : c.getValue().getClienteNombre()));

        filtrados = new FilteredList<>(servicios, s -> true);
        SortedList<ServicioTecnico> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tablaServicios.comparatorProperty());
        tablaServicios.setItems(ordenados);
        tablaServicios.setPlaceholder(new Label("No hay servicios para mostrar"));

        // Filtrar al escribir y al cambiar el tipo.
        cmbFiltroTipo.getItems().add(FILTRO_TODOS);
        for (TipoServicio t : TipoServicio.values()) {
            cmbFiltroTipo.getItems().add(t.getEtiqueta());
        }
        cmbFiltroTipo.setValue(FILTRO_TODOS);
        txtBuscar.textProperty().addListener((obs, viejo, nuevo) -> aplicarFiltro());
        cmbFiltroTipo.valueProperty().addListener((obs, viejo, nuevo) -> aplicarFiltro());

        // Tipo del formulario: al elegirlo se muestran sus campos.
        cmbTipo.getItems().setAll(TipoServicio.values());
        cmbTipo.valueProperty().addListener((obs, viejo, nuevo) -> mostrarCamposDelTipo(nuevo));

        // Seleccionar una fila carga sus datos.
        tablaServicios.getSelectionModel().selectedItemProperty()
                .addListener((obs, viejo, nuevo) -> {
                    if (nuevo != null) {
                        cargarEnFormulario(nuevo);
                    }
                });

        ocultarConfirmacion();
        limpiarFormulario();
        cargarMarcas();
        recargar();
    }

    // ================================================================ Acciones

    // ------------------------------------------------------------ Asistente
    @FXML private Label lblAsistente;
    @FXML private HBox panelMarcas;

    /** Carpeta (junto a la app) con los logos de las marcas autorizadas, en PNG o JPG. */
    private static final java.nio.file.Path CARPETA_MARCAS = java.nio.file.Path.of("marcas");

    /**
     * Muestra en la barra superior las imágenes que haya en la carpeta "marcas".
     * Si la carpeta no existe o está vacía, el panel se oculta.
     */
    private void cargarMarcas() {
        panelMarcas.getChildren().clear(); // la franja solo muestra lo que haya en la carpeta
        if (java.nio.file.Files.isDirectory(CARPETA_MARCAS)) {
            try (java.util.stream.Stream<java.nio.file.Path> archivos = java.nio.file.Files.list(CARPETA_MARCAS)) {
                archivos.filter(p -> p.getFileName().toString().toLowerCase().matches(".*\\.(png|jpg|jpeg)$"))
                        .sorted()
                        .forEach(p -> {
                            javafx.scene.image.ImageView logo =
                                    new javafx.scene.image.ImageView(new javafx.scene.image.Image(p.toUri().toString()));
                            logo.setFitHeight(30);
                            logo.setPreserveRatio(true);
                            logo.setSmooth(true);
                            javafx.scene.layout.StackPane caja = new javafx.scene.layout.StackPane(logo);
                            caja.getStyleClass().add("marca");
                            panelMarcas.getChildren().add(caja);
                        });
            } catch (java.io.IOException e) {
                // Sin logos no es un error de la app: simplemente no se muestran.
            }
        }
        if (!panelMarcas.getChildren().isEmpty()) {
            Label titulo = new Label("Servicio técnico autorizado:");
            titulo.getStyleClass().add("titulo-marcas");
            panelMarcas.getChildren().add(0, titulo);
        }
        mostrar(panelMarcas, !panelMarcas.getChildren().isEmpty());
    }

    /** Consejos que muestra el asistente; cada clic pasa al siguiente (ciclo con índice). */
    private static final String[] CONSEJOS = {
            "Elige el tipo: Diagnóstico pide precio fijo y Reparación pide tarifa por hora.",
            "Escribe en el buscador y la tabla se filtra al instante por código, nombre o cliente.",
            "Haz clic en una fila para cargarla en el formulario y editarla.",
            "Los montos deben ser positivos. Puedes escribir 12000 o 12.000.",
            "Para eliminar, selecciona una fila y confirma en el panel de abajo.",
            "Al recibir una bicicleta registra la fecha y los datos del cliente: correo con @ y teléfono de 8 a 12 dígitos."
    };
    private int consejoActual = 0;

    @FXML
    private void onAyuda() {
        mostrarInfo("Bielo: " + CONSEJOS[consejoActual]);
        consejoActual = (consejoActual + 1) % CONSEJOS.length;
        lblAsistente.setText("¡Otro consejo!");
    }

    @FXML
    private void onNuevo() {
        tablaServicios.getSelectionModel().clearSelection();
        limpiarFormulario();
        txtCodigo.requestFocus();
        mostrarInfo("Ingrese los datos del nuevo servicio.");
    }

    @FXML
    private void onGuardar() {
        ocultarConfirmacion();
        try {
            ServicioTecnico servicio = construirDesdeFormulario();
            boolean esNuevo = servicio.getId() == 0;
            repository.guardar(servicio);
            recargar();
            seleccionarPorId(servicio.getId());
            mostrarExito(esNuevo ? "Servicio " + servicio.getCodigo() + " registrado."
                                 : "Servicio " + servicio.getCodigo() + " actualizado.");
        } catch (ValidacionException e) {
            mostrarError(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError("Error de base de datos: " + e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        tablaServicios.getSelectionModel().clearSelection();
        limpiarFormulario();
        mostrarInfo("Formulario limpio.");
    }

    @FXML
    private void onEliminar() {
        if (seleccionado == null) {
            mostrarError("Seleccione un servicio de la tabla para eliminar.");
            return;
        }
        lblConfirmacion.setText("¿Eliminar " + seleccionado.getCodigo() + " - " + seleccionado.getNombre() + "?");
        panelConfirmacion.setVisible(true);
        panelConfirmacion.setManaged(true);
        lblMensaje.setText("");
    }

    @FXML
    private void onConfirmarEliminar() {
        if (seleccionado == null) {
            ocultarConfirmacion();
            return;
        }
        String codigo = seleccionado.getCodigo();
        try {
            repository.eliminar(seleccionado.getId());
            ocultarConfirmacion();
            limpiarFormulario();
            recargar();
            mostrarExito("Servicio " + codigo + " eliminado.");
        } catch (PersistenciaException e) {
            ocultarConfirmacion();
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onCancelarEliminar() {
        ocultarConfirmacion();
        mostrarInfo("Eliminación cancelada.");
    }

    // ================================================================ Apoyo

    private void recargar() {
        try {
            servicios.setAll(repository.listar());
            aplicarFiltro();
        } catch (PersistenciaException e) {
            mostrarError("No se pudo cargar el listado: " + e.getMessage());
        }
    }

    private void aplicarFiltro() {
        String texto = txtBuscar.getText();
        String filtro = cmbFiltroTipo.getValue();
        TipoServicio tipo = (filtro == null || FILTRO_TODOS.equals(filtro)) ? null : TipoServicio.desdeTexto(filtro);
        filtrados.setPredicate(s -> ServicioRepository.coincide(s, texto, tipo));
        lblTotal.setText(filtrados.size() + " de " + servicios.size() + " servicios");
    }

    private ServicioTecnico construirDesdeFormulario() throws ValidacionException {
        String codigo = txtCodigo.getText() == null ? "" : txtCodigo.getText().trim().toUpperCase();
        String nombre = txtNombre.getText() == null ? "" : txtNombre.getText().trim();
        TipoServicio tipo = cmbTipo.getValue();

        if (codigo.isEmpty()) {
            throw new ValidacionException("El código es obligatorio.");
        }
        if (nombre.isEmpty()) {
            throw new ValidacionException("El nombre (texto descriptivo) es obligatorio.");
        }
        if (tipo == null) {
            throw new ValidacionException("Seleccione el tipo de servicio.");
        }

        long id = seleccionado == null ? 0L : seleccionado.getId();
        ServicioTecnico servicio = switch (tipo) {
            case DIAGNOSTICO -> new Diagnostico(id, codigo, nombre,
                    ServicioRepository.parsearMonto(txtPrecioFijo.getText(), "El precio fijo"));
            case REPARACION -> new Reparacion(id, codigo, nombre,
                    ServicioRepository.parsearMonto(txtTarifaHora.getText(), "La tarifa por hora"));
        };
        servicio.setFechaRecepcion(leerFecha());
        servicio.setCliente(texto(txtClienteNombre), texto(txtClienteCorreo).toLowerCase(), texto(txtClienteTelefono));
        return servicio;
    }

    /** Lee la fecha del DatePicker, también si se escribió a mano y no se presionó Enter. */
    private LocalDate leerFecha() throws ValidacionException {
        String escrito = dpFechaRecepcion.getEditor().getText();
        if (escrito == null || escrito.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(escrito.trim(), FECHA);
        } catch (java.time.format.DateTimeParseException e) {
            throw new ValidacionException("La fecha de recepción debe tener el formato dd-MM-aaaa.");
        }
    }

    /** Texto del campo sin espacios sobrantes (nunca null). */
    private static String texto(TextField campo) {
        return campo.getText() == null ? "" : campo.getText().trim();
    }

    private void cargarEnFormulario(ServicioTecnico s) {
        ocultarConfirmacion();
        seleccionado = s;
        txtCodigo.setText(s.getCodigo());
        txtNombre.setText(s.getNombre());
        cmbTipo.setValue(s.getTipo());
        dpFechaRecepcion.setValue(s.getFechaRecepcion());
        txtClienteNombre.setText(s.getClienteNombre());
        txtClienteCorreo.setText(s.getClienteCorreo());
        txtClienteTelefono.setText(s.getClienteTelefono());
        txtPrecioFijo.clear();
        txtTarifaHora.clear();
        if (s instanceof Diagnostico d) {
            txtPrecioFijo.setText(d.getPrecioFijo().toPlainString());
        } else if (s instanceof Reparacion r) {
            txtTarifaHora.setText(r.getTarifaHora().toPlainString());
        }
        lblModo.setText("Editando " + s.getCodigo());
        btnEliminar.setDisable(false);
        lblMensaje.setText("");
    }

    private void limpiarFormulario() {
        seleccionado = null;
        txtCodigo.clear();
        txtNombre.clear();
        txtPrecioFijo.clear();
        txtTarifaHora.clear();
        txtClienteNombre.clear();
        txtClienteCorreo.clear();
        txtClienteTelefono.clear();
        dpFechaRecepcion.setValue(LocalDate.now()); // por defecto: se recibe hoy
        cmbTipo.setValue(null);
        mostrarCamposDelTipo(null);
        lblModo.setText("Nuevo servicio");
        btnEliminar.setDisable(true);
        ocultarConfirmacion();
    }

    private void mostrarCamposDelTipo(TipoServicio tipo) {
        mostrar(panelDiagnostico, tipo == TipoServicio.DIAGNOSTICO);
        mostrar(panelReparacion, tipo == TipoServicio.REPARACION);
    }

    private void mostrar(Node nodo, boolean visible) {
        nodo.setVisible(visible);
        nodo.setManaged(visible);
    }

    private void seleccionarPorId(long id) {
        for (ServicioTecnico s : tablaServicios.getItems()) {
            if (s.getId() == id) {
                tablaServicios.getSelectionModel().select(s);
                tablaServicios.scrollTo(s);
                return;
            }
        }
        limpiarFormulario();
    }

    private void ocultarConfirmacion() {
        mostrar(panelConfirmacion, false);
    }

    private void mostrarExito(String texto) {
        lblMensaje.getStyleClass().setAll("label", "mensaje", "exito");
        lblMensaje.setText(texto);
    }

    private void mostrarError(String texto) {
        lblMensaje.getStyleClass().setAll("label", "mensaje", "error");
        lblMensaje.setText(texto);
    }

    private void mostrarInfo(String texto) {
        lblMensaje.getStyleClass().setAll("label", "mensaje");
        lblMensaje.setText(texto);
    }
}
