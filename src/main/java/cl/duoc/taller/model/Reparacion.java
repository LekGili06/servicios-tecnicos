package cl.duoc.taller.model;

import java.math.BigDecimal;

/** Servicio de reparación cobrado por hora. */
public class Reparacion extends ServicioTecnico {

    private BigDecimal tarifaHora;

    public Reparacion() {
        super();
    }

    public Reparacion(String codigo, String nombre, BigDecimal tarifaHora) {
        this(0L, codigo, nombre, tarifaHora);
    }

    public Reparacion(long id, String codigo, String nombre, BigDecimal tarifaHora) {
        super(id, codigo, nombre);
        this.tarifaHora = tarifaHora;
    }

    @Override
    public TipoServicio getTipo() {
        return TipoServicio.REPARACION;
    }

    /** Regla: la reparación muestra la tarifa por hora ingresada. */
    @Override
    public String obtenerResultado() {
        return formatearPesos(tarifaHora) + "/h";
    }

    @Override
    public BigDecimal obtenerMonto() {
        return tarifaHora;
    }

    public BigDecimal getTarifaHora() {
        return tarifaHora;
    }

    public void setTarifaHora(BigDecimal tarifaHora) {
        this.tarifaHora = tarifaHora;
    }
}
