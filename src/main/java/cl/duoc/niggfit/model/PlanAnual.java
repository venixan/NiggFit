package cl.duoc.niggfit.model;

import java.time.LocalDate;

public class PlanAnual extends Plan{
    private int cuptasInteres;
    private int pasesInvitado;

    public PlanAnual() {
    }

    public PlanAnual(String idPlan, String nombrePlan, double precioBase, LocalDate fechaInicio, Cliente cliente, Estado estado, int cuptasInteres, int pasesInvitado) {
        super(idPlan, nombrePlan, precioBase, fechaInicio, cliente, estado);
        this.cuptasInteres = cuptasInteres;
        this.pasesInvitado = pasesInvitado;
    }
}
