package cl.duoc.niggfit.model;
        public class Cliente {
        private int rut;
        private char dvRut;
        private String nombreCompleto;
        private int telefono;
        private String correoElectronico;

        public Cliente() {
        }

        public Cliente(int rut, char dvRut, String nombreCompleto, int telefono, String correoElectronico) {
            this.rut = rut;
            this.dvRut = dvRut;
            this.nombreCompleto = nombreCompleto;
            this.telefono = telefono;
            this.correoElectronico = correoElectronico;
        }

        public int getRut() {
            return rut;
        }

        public void setRut(int rut) {
            this.rut = rut;
        }

        public char getDvRut() {
            return dvRut;
        }

        public void setDvRut(char dvRut) {
            this.dvRut = dvRut;
        }

        public String getNombreCompleto() {
            return nombreCompleto;
        }

        public void setNombreCompleto(String nombreCompleto) {
            this.nombreCompleto = nombreCompleto;
        }

        public int getTelefono() {
            return telefono;
        }

        public void setTelefono(int telefono) {
            this.telefono = telefono;
        }

        public String getCorreoElectronico() {
            return correoElectronico;
        }

        public void setCorreoElectronico(String correoElectronico) {
            this.correoElectronico = correoElectronico;
        }

        //Muestra a cliente en la tabla para que se lea mejor, (rut dv - nombre completo)
            @Override
            public String toString() {
                return rut + "-" + dvRut + " " + nombreCompleto;
            }

    }

