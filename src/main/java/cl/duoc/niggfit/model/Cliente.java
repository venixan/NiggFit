package cl.duoc.niggfit.model;
        public class Cliente {
        private int rut;
        private char dvRut;
        private String nombreCompleto;
        private int telefono;
        private String correo;

        public Cliente() {
        }

        public Cliente(int rut, char dvRut, String nombreCompleto, int telefono, String correo) {
            this.rut = rut;
            this.dvRut = dvRut;
            this.nombreCompleto = nombreCompleto;
            this.telefono = telefono;
            this.correo = correo;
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

        public String getCorreo() {
            return correo;
        }

        public void setCorreo(String correo) {
            this.correo = correo;
        }

        //Muestra a cliente en la tabla para que se lea mejor, (rut dv - nombre completo)
            @Override
            public String toString() {
                return rut + "-" + dvRut + " " + nombreCompleto;
            }

    }

