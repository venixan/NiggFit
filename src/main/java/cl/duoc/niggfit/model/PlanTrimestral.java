package cl.duoc.niggfit.model;

import java.time.LocalDate;

public class PlanTrimestral extends Plan {
    private double porcentajeDescuento;
    private int sesionesEvaluacion;

    public PlanTrimestral() {
    }


    public PlanTrimestral(String idPlan, String nombrePlan, double precioBase, LocalDate fechaInicio,
                          Cliente cliente, Estado estado, double porcentajeDescuento, int sesionesEvaluacion) {
        super(idPlan, nombrePlan, precioBase, fechaInicio, cliente, estado);
        this.porcentajeDescuento = porcentajeDescuento;
        this.sesionesEvaluacion = sesionesEvaluacion;
    }

    public double getPorcentajeDescuento() {
        return porcentajeDescuento;
    }

    public void setPorcentajeDescuento(double porcentajeDescuento) {
        this.porcentajeDescuento = porcentajeDescuento;
    }

    public int getSesionesEvaluacion() {
        return sesionesEvaluacion;
    }

    public void setSesionesEvaluacion(int sesionesEvaluacion) {
        this.sesionesEvaluacion = sesionesEvaluacion;
    }

    @Override
    public double calcularMontoTotal() {
        // Calcula 3 meses aplicando el porcentaje de descuento correspondiente
        return (precioBase * 3) * (1 - porcentajeDescuento / 100);
    }

    @Override
    public LocalDate calcularFechaTermino() {
        // Evita error si no hay fecha de inicio asignada
        if (fechaInicio == null) {
            return null;
        }
        // Suma 90 días a la fecha de inicio
        return fechaInicio.plusDays(90 + diasCongelamiento);
    }
    @Override
    public  String toString(){
        return  super.toString()+ "PlanTrimestral"+"porcentajeDescuento=" + porcentajeDescuento +
                ", sesionesEvaluacion=" + sesionesEvaluacion + '}';

    }
}
