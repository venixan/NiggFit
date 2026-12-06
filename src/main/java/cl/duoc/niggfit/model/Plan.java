package cl.duoc.niggfit.model;

import java.time.LocalDate;

public class Plan implements Gestionable{
    protected String idPlan;
    protected String nombrePlan;
    protected double precioBase;
    protected LocalDate fechaInicio;
    protected Cliente cliente;
    protected Estado estado;

}
