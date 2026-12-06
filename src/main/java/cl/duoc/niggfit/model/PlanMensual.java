package cl.duoc.niggfit.model;

import java.time.LocalDate;

public class PlanMensual extends Plan{
    private String renovacionAutomatica;
    private double costoMatricula;

    public PlanMensual() {
    }

    public PlanMensual(String idPlan, String nombrePlan, double precioBase, LocalDate fechaInicio, String estado, String renovacionAutomatica, double costoMatricula) {
        super(idPlan, nombrePlan, precioBase, fechaInicio, estado);
        this.renovacionAutomatica = renovacionAutomatica;
        this.costoMatricula = costoMatricula;
    }

    public String getRenovacionAutomatica() {
        return renovacionAutomatica;
    }

    public void setRenovacionAutomatica(String renovacionAutomatica) {
        this.renovacionAutomatica = renovacionAutomatica;
    }

    public double getCostoMatricula() {
        return costoMatricula;
    }

    public void setCostoMatricula(double costoMatricula) {
        this.costoMatricula = costoMatricula;
    }

    @Override
    public LocalDate calcularFechaTermino() {
        return null;
    }
}
