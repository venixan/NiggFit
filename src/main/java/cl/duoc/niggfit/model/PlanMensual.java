package cl.duoc.niggfit.model;

import java.time.LocalDate;

public class PlanMensual extends Plan{
    private String renovacionAutomatica;
    private double costoMatricula;

    public PlanMensual() {
    }


    public PlanMensual(String idPlan, String nombrePlan, double precioBase, LocalDate fechaInicio,
                       Cliente cliente, Estado estado, String renovacionAutomatica, double costoMatricula) {
        super(idPlan, nombrePlan, precioBase, fechaInicio, cliente, estado);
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
    public double calcularMontoTotal() {
        // Suma el precio base del mes más el costo de matrícula
        return precioBase + costoMatricula;
    }

    @Override
    public LocalDate calcularFechaTermino() {
        // Evita error si no hay fecha de inicio asignada
        if (fechaInicio == null) {
            return null;
        }
        // Calcula la fecha en que termina el plan: suma a la fecha de inicio los días base
        //del tipo de plan (30, 90 o 365) más los días de congelamiento.
        return fechaInicio.plusDays(30 + diasCongelamiento);
    }

    @Override
    public String toString(){
        return super.toString() + "PlanMensual{" +
                "renovacionAutomatica='" + renovacionAutomatica + '\'' +
                ", costoMatricula=" + costoMatricula + '}';

    }
}
