package cl.duoc.taller.model;

import java.math.BigDecimal;

/** Servicio de evaluación con un precio fijo. */
public class Diagnostico extends ServicioTecnico {

    private BigDecimal precioFijo;

    public Diagnostico() {
        super();
    }

    public Diagnostico(String codigo, String nombre, BigDecimal precioFijo) {
        this(0L, codigo, nombre, precioFijo);
    }

    public Diagnostico(long id, String codigo, String nombre, BigDecimal precioFijo) {
        super(id, codigo, nombre);
        this.precioFijo = precioFijo;
    }

    @Override
    public TipoServicio getTipo() {
        return TipoServicio.DIAGNOSTICO;
    }

    /** Regla: el diagnóstico muestra el precio fijo ingresado. */
    @Override
    public String obtenerResultado() {
        return formatearPesos(precioFijo) + " fijo";
    }

    @Override
    public BigDecimal obtenerMonto() {
        return precioFijo;
    }

    public BigDecimal getPrecioFijo() {
        return precioFijo;
    }

    public void setPrecioFijo(BigDecimal precioFijo) {
        this.precioFijo = precioFijo;
    }
}
