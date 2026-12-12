package cl.duoc.niggfit.model;

import java.time.LocalDate;

public class PlanAnual extends Plan{
    private int cuotaSinInteres;
    private int pasesInvitado;

    public PlanAnual() {
    }



    public PlanAnual(String idPlan, String nombrePlan, double precioBase, LocalDate fechaInicio,
                     Cliente cliente, Estado estado, int cuotaSinInteres, int pasesInvitado) {
        super(idPlan, nombrePlan, precioBase, fechaInicio, cliente, estado);
        this.cuotaSinInteres = cuotaSinInteres;
        this.pasesInvitado = pasesInvitado;
    }

    public int getCuotaSinInteres() {
        return cuotaSinInteres;
    }

    public void setCuotaSinInteres(int cuotaSinInteres) {
        this.cuotaSinInteres = cuotaSinInteres;
    }

    public int getPasesInvitado() {
        return pasesInvitado;
    }

    public void setPasesInvitado(int pasesInvitado) {
        this.pasesInvitado = pasesInvitado;
    }

    @Override
    public double calcularMontoTotal() {
        // Calcula 12 meses con el 20% de descuento fijo
        return (precioBase * 12) * 0.80;
    }

    @Override
    public LocalDate calcularFechaTermino() {
        // Evita error si no hay fecha de inicio asignada
        if (fechaInicio == null) {
            return null;
        }
        // Suma 365 días a la fecha de inicio
        return fechaInicio.plusDays(365 + diasCongelamiento);
    }
    @Override
    public String toString() {
        return super.toString() + "PlanAnual{" +
                "cuotasSinInteres=" + cuotaSinInteres +
                ", pasesInvitado=" + pasesInvitado + '}';
    }
}
