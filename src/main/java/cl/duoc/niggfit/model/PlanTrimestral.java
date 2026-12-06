package cl.duoc.niggfit.model;

import java.time.LocalDate;

public class PlanTrimestral extends Plan {
    private double porcentajeDescuento;
    private int sesionesEvaluacion;

    public PlanTrimestral() {
    }

    public PlanTrimestral(String idPlan, String nombrePlan, double precioBase, LocalDate fechaInicio, String estado, double porcentajeDescuento, int sesionesEvaluacion) {
        super(idPlan, nombrePlan, precioBase, fechaInicio, estado);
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
    public LocalDate calcularFechaTermino() {
        return null;
    }
}
