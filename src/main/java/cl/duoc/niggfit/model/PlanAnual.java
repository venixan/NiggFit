package cl.duoc.niggfit.model;

import java.time.LocalDate;

public class PlanAnual extends Plan{
    private int cuotasSinInteres;
    private int pasesInvitado;

    public PlanAnual() {
    }

    public PlanAnual(String idPlan, String nombrePlan, double precioBase, LocalDate fechaInicio, String estado, int cuotasSinInteres, int pasesInvitado) {
        super(idPlan, nombrePlan, precioBase, fechaInicio, estado);
        this.cuotasSinInteres = cuotasSinInteres;
        this.pasesInvitado = pasesInvitado;
    }

    public int getCuotasSinInteres() {
        return cuotasSinInteres;
    }

    public void setCuotasSinInteres(int cuotasSinInteres) {
        this.cuotasSinInteres = cuotasSinInteres;
    }

    public int getPasesInvitado() {
        return pasesInvitado;
    }

    public void setPasesInvitado(int pasesInvitado) {
        this.pasesInvitado = pasesInvitado;
    }

    @Override
    public LocalDate calcularFechaTermino() {
        return null;
    }
}
