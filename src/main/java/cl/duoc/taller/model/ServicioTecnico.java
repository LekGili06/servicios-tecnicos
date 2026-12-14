package cl.duoc.taller.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Objects;

/**
 * Clase abstracta con los atributos comunes a todos los servicios del taller.
 * No se puede instanciar directamente: siempre es un Diagnostico o una Reparacion.
 */
public abstract class ServicioTecnico implements Cotizable {

    private long id;
    private String codigo;
    private String nombre;

    // Recepción de la bicicleta: fecha y datos del cliente (comunes a ambos subtipos)
    private LocalDate fechaRecepcion;
    private String clienteNombre;
    private String clienteCorreo;
    private String clienteTelefono;

    protected ServicioTecnico() {
    }

    protected ServicioTecnico(long id, String codigo, String nombre) {
        this.id = id;
        this.codigo = codigo;
        this.nombre = nombre;
    }

    /** Cada subclase indica su tipo; se usa para guardarlo en la BD. */
    public abstract TipoServicio getTipo();

    /** Formatea un monto como peso chileno sin decimales: 12000 -> "$12.000". */
    protected static String formatearPesos(BigDecimal monto) {
        if (monto == null) {
            return "$0";
        }
        NumberFormat nf = NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL"));
        return "$" + nf.format(monto);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getClienteNombre() {
        return clienteNombre;
    }

    public void setClienteNombre(String clienteNombre) {
        this.clienteNombre = clienteNombre;
    }

    public String getClienteCorreo() {
        return clienteCorreo;
    }

    public void setClienteCorreo(String clienteCorreo) {
        this.clienteCorreo = clienteCorreo;
    }

    public String getClienteTelefono() {
        return clienteTelefono;
    }

    public void setClienteTelefono(String clienteTelefono) {
        this.clienteTelefono = clienteTelefono;
    }

    public LocalDate getFechaRecepcion() {
        return fechaRecepcion;
    }

    public void setFechaRecepcion(LocalDate fechaRecepcion) {
        this.fechaRecepcion = fechaRecepcion;
    }

    /** Asigna los tres datos del cliente de una vez. */
    public void setCliente(String nombre, String correo, String telefono) {
        this.clienteNombre = nombre;
        this.clienteCorreo = correo;
        this.clienteTelefono = telefono;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ServicioTecnico that)) return false;
        return id == that.id && Objects.equals(codigo, that.codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, codigo);
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre + " (" + getTipo() + ") " + obtenerResultado();
    }
}
