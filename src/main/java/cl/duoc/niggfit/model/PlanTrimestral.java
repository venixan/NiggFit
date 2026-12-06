package cl.duoc.niggfit.model;

import java.time.LocalDate;

public class PlanTrimestral extends Plan {
    private double porcenbtajeDescuento;
    private int sesionesEvaluacion;

    public PlanTrimestral() {
    }

    public PlanTrimestral(String idPlan, String nombrePlan, double precioBase, LocalDate fechaInicio, String estado, double porcenbtajeDescuento, int sesionesEvaluacion) {
        super(idPlan, nombrePlan, precioBase, fechaInicio, estado);
        this.porcenbtajeDescuento = porcenbtajeDescuento;
        this.sesionesEvaluacion = sesionesEvaluacion;
    }

    public double getPorcenbtajeDescuento() {
        return porcenbtajeDescuento;
    }

    public void setPorcenbtajeDescuento(double porcenbtajeDescuento) {
        this.porcenbtajeDescuento = porcenbtajeDescuento;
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
