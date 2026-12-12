package cl.duoc.niggfit.model;

import java.time.LocalDate;

public abstract class Plan implements Gestionable{
    protected String idPlan;
    protected String nombrePlan;
    protected double precioBase;
    protected LocalDate fechaInicio;
    protected Cliente cliente;
    protected Estado estado;
    protected int diasCongelamiento;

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

    public int getDiasCongelamiento() {
        return diasCongelamiento;
    }

    public void setDiasCongelamiento(int diasCongelamiento) {
        this.diasCongelamiento = diasCongelamiento;
    }


    // Método abstracto
    // Calcula el monto total del plan; cada subclase define su propia fórmula (precio, matrícula o descuentos).
    public abstract double calcularMontoTotal();


    // Calcula la fecha en que vence el plan; cada subclase suma los días que corresponden a su duración.
    //1. Valida que fechaInicio y fechaTermino no sean null para evitar NullPointerException.
    //2. Obtiene la fecha de término llamando a calcularFechaTermino() (polimorfismo según el plan).
    //3. Convierte ambas fechas a días desde el 1970-01-01 con toEpochDay() y resta: término - hoy.
    //4. Si el resultado es negativo (plan vencido), devuelve 0L; si está vigente, devuelve los días que faltan.
    @Override
    public Long calcularDiasRestantes() {
        LocalDate hoy = LocalDate.now();
        LocalDate fechaTermino = calcularFechaTermino();
        if (fechaTermino == null) {
            return 0L;
        }
        long dias = fechaTermino.toEpochDay() - hoy.toEpochDay();
        return dias < 0 ? 0 : dias; // Si ya venció, devuelve 0 días restantes
    }

    public double getMontoTotal(){
        return calcularMontoTotal();
    }
    public LocalDate getFechaTermino() {
        return calcularFechaTermino();
    }
    public long getDiasRestantes() {
        return calcularDiasRestantes();
    }
    //Esto es para que sea legible y no de nombres raros
    @Override
    public String toString() {
        return "Plan{" +
                "idPlan='" + idPlan + '\'' +
                ", nombrePlan='" + nombrePlan + '\'' +
                ", precioBase=" + precioBase +
                ", fechaInicio=" + fechaInicio +
                ", estado=" + estado +
                ", cliente=" + cliente +
                '}';
    }
}
