package cl.duoc.niggfit.model;

import java.time.LocalDate;

public class PlanAnual extends Plan{
    private int cuotaSinInteres;
    private int pasesInvitado;

    public PlanAnual() {
    }

    public PlanAnual(String idPlan, String nombrePlan, double precioBase, LocalDate fechaInicio, Cliente cliente, Estado estado, int cuotaSinInteres, int pasesInvitado) {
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
    public LocalDate calcularFechaTermino() {
        return null;
    }

    @Override
    public Long calcularDiasRestantes() {
        return 0L;
    }
}
