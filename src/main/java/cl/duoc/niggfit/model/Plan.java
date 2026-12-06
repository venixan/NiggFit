package cl.duoc.niggfit.model;

import java.time.LocalDate;
import java.util.Date;

public abstract class Plan {


    private String idPlan;
    private String nombrePlan;
    private double precioBase;
    private LocalDate fechaInicio;
    private String estado;


    protected Plan() {
    }

    public Plan(String idPlan, String nombrePlan, double precioBase, LocalDate fechaInicio, String estado) {
        this.idPlan = idPlan;
        this.nombrePlan = nombrePlan;
        this.precioBase = precioBase;
        this.fechaInicio = fechaInicio;
        this.estado = estado;
    }

    public String getIdPlan() {
        return idPlan;
    }

    public String getNombrePlan() {
        return nombrePlan;
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public String getEstado() {
        return estado;
    }

    public void setIdPlan(String idPlan) {
        this.idPlan = idPlan;
    }

    public void setNombrePlan(String nombrePlan) {
        this.nombrePlan = nombrePlan;
    }

    public void setPrecioBase(double precioBase) {
        this.precioBase = precioBase;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
