package cl.duoc.niggfit.model;

import java.time.LocalDate;
import java.util.Date;

public abstract class Plan implements Gestionable {


    private String idPlan;
    private String nombrePlan;
    private double precioBase;
    private LocalDate fechaInicio;
    private String estado;


    protected Plan() {
    }

    public Plan(String idPlan, String nombrePlan, double precioBase, LocalDate fechaInicio, String estado) {
        this.idPlan = idPlan;
        this.nombrePlan = nombrePlan;
        this.precioBase = precioBase;
        this.fechaInicio = fechaInicio;
        this.estado = estado;
    }

    public String getIdPlan() {
        return idPlan;
    }

    public String getNombrePlan() {
        return nombrePlan;
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public String getEstado() {
        return estado;
    }

    public void setIdPlan(String idPlan) {
        this.idPlan = idPlan;
    }

    public void setNombrePlan(String nombrePlan) {
        this.nombrePlan = nombrePlan;
    }

    public void setPrecioBase(double precioBase) {
        this.precioBase = precioBase;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

//Metodo para verificar cuantos días le queda de plan al cliente
    @Override
    public Long calcularDiasRestantes() {
        LocalDate hoy = LocalDate.now();
        LocalDate termino = calcularFechaTermino();
        long dias = 0;

        while (hoy.isBefore(termino)){
           hoy =  hoy.plusDays(1);
            dias++;
        }

        return dias;
    }
}
