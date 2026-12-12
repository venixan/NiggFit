module cl.duoc.niggfit {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires org.kordamp.bootstrapfx.core;
    requires java.sql;

    opens cl.duoc.niggfit to javafx.fxml;
    opens cl.duoc.niggfit.controller to javafx.fxml;
    exports cl.duoc.niggfit;
    exports cl.duoc.niggfit.controller;
    exports cl.duoc.niggfit.model;
}

    /*
     * TORPEDO RÁPIDO - SI DA ERROR DE VERSIONES EN EL PC DEL DUOC:
     * 1. Ver Java del PC en terminal: java -version
     * 2. Cambiar SDK y Language Level (mínimo 9): File -> Project Structure -> Project
     * 3. Igualar versión de Java en pom.xml (<maven.compiler.source> y <target>)
     * 4. Recargar Maven (flechas circulares en pestaña Maven) -> Build -> Rebuild Project
     */
