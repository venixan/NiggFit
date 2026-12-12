package cl.duoc.niggfit.model;

//Sirve para guardar una lista cerrada Y FIJA de opciones (como menu de opciones válidas)
public enum Estado {

        PENDIENTE_DE_PAGO("Pendiente de Pago"),
        ACTIVO("Activo"),
        FINALIZADO("Finalizado");

        private final String descripcion;

        Estado(String descripcion) {
            this.descripcion = descripcion;
        }

        public String getDescripcion() {
            return descripcion;
        }

        @Override
        public String toString() {
            return descripcion;
        }
    }

