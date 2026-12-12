package cl.duoc.niggfit.model;

import java.time.LocalDate;

public interface Gestionable {
    LocalDate calcularFechaTermino();

    Long calcularDiasRestantes();
}
