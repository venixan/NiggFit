package cl.duoc.niggfit.model;

import java.time.LocalDate;
import java.util.Date;

public abstract class Plan implements Gestionable{
    protected String idPlan;
    protected String nombrePlan;
    protected double precioBase;
    protected LocalDate fechaInicio;
    protected Cliente cliente;
    protected Estado estado;

    public Plan() {
    }

    public Plan(String idPlan, String nombrePlan, double precioBase, LocalDate fechaInicio, Cliente cliente, Estado estado) {
        this.idPlan = idPlan;
        this.nombrePlan = nombrePlan;
        this.precioBase = precioBase;
        this.fechaInicio = fechaInicio;
        this.cliente = cliente;
        this.estado = estado;
    }

    public String getIdPlan() {
        return idPlan;
    }

    public void setIdPlan(String idPlan) {
        this.idPlan = idPlan;
    }

    public String getNombrePlan() {
        return nombrePlan;
    }

    public void setNombrePlan(String nombrePlan) {
        this.nombrePlan = nombrePlan;
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(double precioBase) {
        this.precioBase = precioBase;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Estado getEstado() {
        return estado;
    }

    public void setEstado(Estado estado) {
        this.estado = estado;
    }
}
