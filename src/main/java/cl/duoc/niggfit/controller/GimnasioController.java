package cl.duoc.niggfit.controller;

import cl.duoc.niggfit.model.Cliente;
import cl.duoc.niggfit.model.Estado;
import cl.duoc.niggfit.model.Plan;
import cl.duoc.niggfit.model.PlanAnual;
import cl.duoc.niggfit.model.PlanMensual;
import cl.duoc.niggfit.model.PlanTrimestral;
import cl.duoc.niggfit.repository.PlanRepository;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import cl.duoc.niggfit.exception.ReglaNegocioException;

public class GimnasioController {

    @FXML
    private Label labelTitulo;
    @FXML
    private TextField textFieldRut;
    @FXML
    private TextField textFieldDvRut;
    @FXML
    private TextField textFieldNombreCompleto;
    @FXML
    private TextField textFieldTelefono;
    @FXML
    private TextField textFieldCorreo;

    @FXML
    private TextField textFieldIdPlan;
    @FXML
    private ComboBox<String> comboBoxNombrePlan;
    @FXML
    private TextField textFieldPrecioBase;
    @FXML
    private DatePicker datePickerFechaInicio;
    @FXML
    private ComboBox<Estado> comboBoxEstado;
    @FXML
    private ComboBox<String> comboBoxTipo;

    @FXML
    private VBox vboxMensual;
    @FXML
    private ComboBox<String> comboBoxRenovacion;
    @FXML
    private TextField textFieldCostoMatricula;

    @FXML
    private VBox vboxTrimestral;
    @FXML
    private TextField textFieldPorcentajeDescuento;
    @FXML
    private TextField textFieldSesionesEvaluacion;

    @FXML
    private VBox vboxAnual;
    @FXML
    private ComboBox<Integer> comboBoxCuotas;
    @FXML
    private TextField textFieldPasesInvitado;

    @FXML
    private Label labelListadoPlanes;
    @FXML
    private TextField textFieldBuscarId;
    @FXML
    private TableView<Plan> tableViewPlanes;
    @FXML
    private TableColumn<Plan, String> tableColumnIdPlan;
    @FXML
    private TableColumn<Plan, String> tableColumnNombrePlan;
    @FXML
    private TableColumn<Plan, String> tableColumnTipo;
    @FXML
    private TableColumn<Plan, String> tableColumnCliente;
    @FXML
    private TableColumn<Plan, LocalDate> tableColumnFechaInicio;
    @FXML
    private TableColumn<Plan, LocalDate> tableColumnFechaTermino;
    @FXML
    private TableColumn<Plan, Long> tableColumnDiasRestantes;
    @FXML
    private TableColumn<Plan, String> tableColumnEstado;
    @FXML
    private TableColumn<Plan, String> tableColumnMontoTotal;
    @FXML
    private Label labelMensaje;
    @FXML
    private Label labelCantidadPlanes;

    private List<Plan> listaPlanes = new ArrayList<>();
    private ObservableList<Plan> datosTabla = FXCollections.observableArrayList();
    private int contadorId = 1;
    private PlanRepository repository = new PlanRepository();

    @FXML
    public void initialize() {
        // Cargo opciones iniciales en los ComboBox
        comboBoxNombrePlan.getItems().addAll("Plan Base", "Plan Full", "Plan Black");
        comboBoxEstado.getItems().addAll(Estado.values());
        //se le pone pendiente de pago ya que esa seria el estado inicial: el plan recien se registra y aun no se paga.
        comboBoxEstado.setValue(Estado.PENDIENTE_DE_PAGO);
        comboBoxTipo.getItems().addAll("Mensual", "Trimestral", "Anual");
        comboBoxRenovacion.getItems().addAll("Sí", "No");
        comboBoxRenovacion.setValue("Sí");
        comboBoxCuotas.getItems().addAll(1, 3, 6, 12);
        comboBoxCuotas.setValue(6);
        datePickerFechaInicio.setValue(LocalDate.now());

        configurarTabla();
        configurarColorPorEstado();
        tableViewPlanes.setItems(datosTabla);
        cargarPlanes();
        textFieldIdPlan.setText(generarId());

        // Habilito solo los campos del tipo de plan elegido
        comboBoxTipo.valueProperty().addListener((obs, viejo, nuevo) -> cambiarCamposTipo(nuevo));
        cambiarCamposTipo(comboBoxTipo.getValue());

        // Si pincho una fila de la tabla, cargo sus datos en el formulario
        tableViewPlanes.getSelectionModel().selectedItemProperty().addListener((obs, viejo, seleccionado) -> {
            if (seleccionado != null) {
                cargarDatosEnFormulario(seleccionado);
            } else {
                limpiar();
            }
        });
    }

    //Esto muestra una ventanita con un mensaje.
    private void mostrarMensajito(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.show();
    }

    private void configurarTabla() {
        tableColumnIdPlan.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getIdPlan()));
        tableColumnNombrePlan.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNombrePlan()));
        tableColumnTipo.setCellValueFactory(cell -> new SimpleStringProperty(tipoDePlan(cell.getValue())));
        tableColumnCliente.setCellValueFactory(cell -> {
            Cliente c = cell.getValue().getCliente();
            return new SimpleStringProperty(c != null ? c.toString() : "");
        });
        tableColumnFechaInicio.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getFechaInicio()));
        tableColumnFechaTermino.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().calcularFechaTermino()));
        tableColumnDiasRestantes.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().calcularDiasRestantes()));
        tableColumnEstado.setCellValueFactory(cell -> {
            Estado e = cell.getValue().getEstado();
            return new SimpleStringProperty(e != null ? e.toString() : "");
        });
        tableColumnMontoTotal.setCellValueFactory(cell ->
                new SimpleStringProperty("$" + Math.round(cell.getValue().calcularMontoTotal())));
    }
    // I2: cada fila de la tabla toma un color según el estado del plan.
    // JavaFX reutiliza las filas al hacer scroll o recargar, por eso primero
    // se quitan los estilos anteriores y después se pone el que corresponde.
    private void configurarColorPorEstado() {
        tableViewPlanes.setRowFactory(tabla -> new TableRow<Plan>() {
            @Override
            protected void updateItem(Plan plan, boolean vacia) {
                super.updateItem(plan, vacia);
                getStyleClass().removeAll("fila-pendiente", "fila-activo", "fila-finalizado");
                if (vacia || plan == null || plan.getEstado() == null) {
                    return;
                }
                if (plan.getEstado() == Estado.PENDIENTE_DE_PAGO) {
                    getStyleClass().add("fila-pendiente");
                } else if (plan.getEstado() == Estado.ACTIVO) {
                    getStyleClass().add("fila-activo");
                } else if (plan.getEstado() == Estado.FINALIZADO) {
                    getStyleClass().add("fila-finalizado");
                }
            }
        });
    }

    @FXML
    private void registrarPlan() {
        try {
            if (textFieldRut.getText().isBlank() || textFieldDvRut.getText().isBlank() || textFieldNombreCompleto.getText().isBlank()
                    || textFieldTelefono.getText().isBlank() || textFieldCorreo.getText().isBlank() || comboBoxNombrePlan.getValue() == null
                    || textFieldPrecioBase.getText().isBlank() || datePickerFechaInicio.getValue() == null || comboBoxTipo.getValue() == null) {
                labelMensaje.setText("Complete todos los campos obligatorios");
                return;
            }

            int rut = Integer.parseInt(textFieldRut.getText().trim());
            String dv = textFieldDvRut.getText().trim().toUpperCase();
            String nombreCompleto = textFieldNombreCompleto.getText().trim();
            int telefono = Integer.parseInt(textFieldTelefono.getText().trim());
            String correo = textFieldCorreo.getText().trim();
            String nombrePlan = comboBoxNombrePlan.getValue();
            double precioBase = Double.parseDouble(textFieldPrecioBase.getText().trim());
            LocalDate fechaInicio = datePickerFechaInicio.getValue();

            String tipo = comboBoxTipo.getValue().toString();
            if (rut < 1000000 || rut > 99999999) {
                labelMensaje.setText("El RUT debe tener 7 u 8 dígitos");
                return;
            }
            if (dv.length() != 1 || !"0123456789K".contains(dv)) {
                labelMensaje.setText("El dígito verificador debe ser un número del 0 al 9 o K");
                return;
            }
            if (nombreCompleto.length() < 5 || nombreCompleto.length() > 100) {
                labelMensaje.setText("El nombre debe tener entre 5 y 100 caracteres");
                return;
            }
            if (telefono < 900000000 || telefono > 999999999) {
                labelMensaje.setText("El teléfono debe tener 9 dígitos y empezar con 9");
                return;
            }
            if (!correo.contains("@") || !(correo.endsWith(".cl") || correo.endsWith(".com"))) {
                labelMensaje.setText("El correo debe tener el formato usuario@dominio.cl o usuario@dominio.com");
                return;
            }
            if (correo.indexOf("@") < 1) {
                labelMensaje.setText("El correo debe tener texto antes del @");
                return;
            }
            if (precioBase < 20000 || precioBase > 150000) {
                labelMensaje.setText("El precio base debe estar entre 20000 y 150000");
                return;
            }
            if (fechaInicio.isBefore(LocalDate.of(2026, 1, 1)) || fechaInicio.isAfter(LocalDate.now().plusYears(1))) {
                labelMensaje.setText("La fecha de inicio debe estar entre 2026-01-01 y un año desde hoy");
                return;
            }

            Cliente cliente = new Cliente(rut, dv.charAt(0), nombreCompleto, telefono, correo);
            String idPlan = generarId();
            Estado estado = Estado.PENDIENTE_DE_PAGO;

            Plan plan;
            if (tipo.equals("Mensual")) {
                if (comboBoxRenovacion.getValue() == null || textFieldCostoMatricula.getText().isBlank()) {
                    labelMensaje.setText("Ingrese la renovación y el costo de matrícula");
                    return;
                }
                String renovacion = comboBoxRenovacion.getValue();
                double costoMatricula = Double.parseDouble(textFieldCostoMatricula.getText());
                if (costoMatricula < 0 || costoMatricula > 25000) {
                    labelMensaje.setText("La matrícula debe estar entre 0 y 25000");
                    return;
                }
                plan = new PlanMensual(idPlan, nombrePlan, precioBase, fechaInicio, cliente, estado, renovacion, costoMatricula);
            } else if (tipo.equals("Trimestral")) {
                if (textFieldPorcentajeDescuento.getText().isBlank() || textFieldSesionesEvaluacion.getText().isBlank()) {
                    labelMensaje.setText("Ingrese el descuento y las sesiones de evaluación");
                    return;
                }
                double porcentajeDescuento = Double.parseDouble(textFieldPorcentajeDescuento.getText());
                int sesionesEvaluacion = Integer.parseInt(textFieldSesionesEvaluacion.getText());
                if (porcentajeDescuento < 10 || porcentajeDescuento > 25) {
                    labelMensaje.setText("El descuento debe estar entre 10 y 25");
                    return;
                }
                if (sesionesEvaluacion < 1 || sesionesEvaluacion > 3) {
                    labelMensaje.setText("Las sesiones de evaluación deben estar entre 1 y 3");
                    return;
                }
                plan = new PlanTrimestral(idPlan, nombrePlan, precioBase, fechaInicio, cliente, estado, porcentajeDescuento, sesionesEvaluacion);
            } else if (tipo.equals("Anual")) {
                if (comboBoxCuotas.getValue() == null || textFieldPasesInvitado.getText().isBlank()) {
                    labelMensaje.setText("Ingrese las cuotas y los pases de invitado");
                    return;
                }
                int cuotasSinInteres = comboBoxCuotas.getValue();
                int pasesInvitado = Integer.parseInt(textFieldPasesInvitado.getText());
                if (pasesInvitado < 1 || pasesInvitado > 4) {
                    labelMensaje.setText("Los pases de invitado deben estar entre 1 y 4");
                    return;
                }
                plan = new PlanAnual(idPlan, nombrePlan, precioBase, fechaInicio, cliente, estado, cuotasSinInteres, pasesInvitado);
            } else {
                labelMensaje.setText("Tipo de plan no válido");
                return;
            }

            boolean resp = repository.agregarPlan(plan);
            if (resp) {
                mostrarMensajito("PLAN REGISTRADO");
                limpiar();
                cargarPlanes();
            } else {
                mostrarMensajito("PLAN NO REGISTRADO");
            }
        } catch (NumberFormatException e) {
            labelMensaje.setText("Ingrese valores numéricos válidos");
        } catch (ReglaNegocioException e) {
                labelMensaje.setText(e.getMessage());
        } catch (Exception ex) {
            labelMensaje.setText(ex.getMessage());
        }
    }

    @FXML
    private void modificarPlan() {
        try {
            if (textFieldIdPlan.getText().isBlank() || tableViewPlanes.getSelectionModel().getSelectedItem() == null) {
                labelMensaje.setText("Seleccione un plan de la tabla para modificar");
                return;
            }
            if (textFieldRut.getText().isBlank() || textFieldDvRut.getText().isBlank() || textFieldNombreCompleto.getText().isBlank()
                    || textFieldTelefono.getText().isBlank() || textFieldCorreo.getText().isBlank() || comboBoxNombrePlan.getValue() == null
                    || textFieldPrecioBase.getText().isBlank() || datePickerFechaInicio.getValue() == null || comboBoxTipo.getValue() == null
                    || comboBoxEstado.getValue() == null) {
                labelMensaje.setText("Complete todos los campos obligatorios");
                return;
            }

            int rut = Integer.parseInt(textFieldRut.getText().trim());
            String dv = textFieldDvRut.getText().trim().toUpperCase();
            String nombreCompleto = textFieldNombreCompleto.getText().trim();
            int telefono = Integer.parseInt(textFieldTelefono.getText().trim());
            String correo = textFieldCorreo.getText().trim();
            String nombrePlan = comboBoxNombrePlan.getValue();
            double precioBase = Double.parseDouble(textFieldPrecioBase.getText().trim());
            LocalDate fechaInicio = datePickerFechaInicio.getValue();

            String tipo = comboBoxTipo.getValue().toString();
            if (rut < 1000000 || rut > 99999999) {
                labelMensaje.setText("El RUT debe tener 7 u 8 dígitos");
                return;
            }
            if (dv.length() != 1 || !"0123456789K".contains(dv)) {
                labelMensaje.setText("El dígito verificador debe ser un número del 0 al 9 o K");
                return;
            }
            if (nombreCompleto.length() < 5 || nombreCompleto.length() > 100) {
                labelMensaje.setText("El nombre debe tener entre 5 y 100 caracteres");
                return;
            }
            if (telefono < 900000000 || telefono > 999999999) {
                labelMensaje.setText("El teléfono debe tener 9 dígitos y empezar con 9");
                return;
            }
            if (!correo.contains("@") || !(correo.endsWith(".cl") || correo.endsWith(".com"))) {
                labelMensaje.setText("El correo debe tener el formato usuario@dominio.cl o usuario@dominio.com");
                return;
            }
            if (correo.indexOf("@") < 1) {
                labelMensaje.setText("El correo debe tener texto antes del @");
                return;
            }
            if (precioBase < 20000 || precioBase > 150000) {
                labelMensaje.setText("El precio base debe estar entre 20000 y 150000");
                return;
            }
            if (fechaInicio.isBefore(LocalDate.of(2026, 1, 1)) || fechaInicio.isAfter(LocalDate.now().plusYears(1))) {
                labelMensaje.setText("La fecha de inicio debe estar entre 2026-01-01 y un año desde hoy");
                return;
            }

            Cliente cliente = new Cliente(rut, dv.charAt(0), nombreCompleto, telefono, correo);
            // Al modificar se mantiene el mismo ID y se usa el estado elegido en el combo
            String idPlan = textFieldIdPlan.getText();
            Estado estado = comboBoxEstado.getValue();

            Plan plan;
            if (tipo.equals("Mensual")) {
                if (comboBoxRenovacion.getValue() == null || textFieldCostoMatricula.getText().isBlank()) {
                    labelMensaje.setText("Ingrese la renovación y el costo de matrícula");
                    return;
                }
                String renovacion = comboBoxRenovacion.getValue();
                double costoMatricula = Double.parseDouble(textFieldCostoMatricula.getText());
                if (costoMatricula < 0 || costoMatricula > 25000) {
                    labelMensaje.setText("La matrícula debe estar entre 0 y 25000");
                    return;
                }
                plan = new PlanMensual(idPlan, nombrePlan, precioBase, fechaInicio, cliente, estado, renovacion, costoMatricula);
            } else if (tipo.equals("Trimestral")) {
                if (textFieldPorcentajeDescuento.getText().isBlank() || textFieldSesionesEvaluacion.getText().isBlank()) {
                    labelMensaje.setText("Ingrese el descuento y las sesiones de evaluación");
                    return;
                }
                double porcentajeDescuento = Double.parseDouble(textFieldPorcentajeDescuento.getText());
                int sesionesEvaluacion = Integer.parseInt(textFieldSesionesEvaluacion.getText());
                if (porcentajeDescuento < 10 || porcentajeDescuento > 25) {
                    labelMensaje.setText("El descuento debe estar entre 10 y 25");
                    return;
                }
                if (sesionesEvaluacion < 1 || sesionesEvaluacion > 3) {
                    labelMensaje.setText("Las sesiones de evaluación deben estar entre 1 y 3");
                    return;
                }
                plan = new PlanTrimestral(idPlan, nombrePlan, precioBase, fechaInicio, cliente, estado, porcentajeDescuento, sesionesEvaluacion);
            } else if (tipo.equals("Anual")) {
                if (comboBoxCuotas.getValue() == null || textFieldPasesInvitado.getText().isBlank()) {
                    labelMensaje.setText("Ingrese las cuotas y los pases de invitado");
                    return;
                }
                int cuotasSinInteres = comboBoxCuotas.getValue();
                int pasesInvitado = Integer.parseInt(textFieldPasesInvitado.getText());
                if (pasesInvitado < 1 || pasesInvitado > 4) {
                    labelMensaje.setText("Los pases de invitado deben estar entre 1 y 4");
                    return;
                }
                plan = new PlanAnual(idPlan, nombrePlan, precioBase, fechaInicio, cliente, estado, cuotasSinInteres, pasesInvitado);
            } else {
                labelMensaje.setText("Tipo de plan no válido");
                return;
            }

            boolean resp = repository.modificarPlan(plan);
            if (resp) {
                mostrarMensajito("PLAN MODIFICADO");
                cargarPlanes();
                limpiar();
            } else {
                mostrarMensajito("PLAN NO MODIFICADO");
            }
        } catch (NumberFormatException e) {
            labelMensaje.setText("Ingrese valores numéricos válidos");
        }catch (ReglaNegocioException e) {
            labelMensaje.setText(e.getMessage());
        } catch (Exception ex) {
            labelMensaje.setText(ex.getMessage());
        }

    }

    @FXML
    private void eliminarPlan() {
        Plan seleccionado = tableViewPlanes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            labelMensaje.setText("Selecciona un plan en la tabla para eliminar.");
            return;
        }
        try {
            if (repository.eliminarPlan(seleccionado.getIdPlan())) {
                mostrarMensajito("Plan Eliminado");
                cargarPlanes();
                limpiar();
            } else {
                mostrarMensajito("No se pudo eliminar, Revisa la consola.");
            }
        } catch (SQLException e) {
            labelMensaje.setText("Error: " + e.getMessage());
        }
    }


    @FXML
    private void buscarPlan() {
        String idBuscar = textFieldBuscarId.getText().trim();
        if (idBuscar.isEmpty()) {
            actualizarTabla(listaPlanes);
            labelMensaje.setText("Mostrando todos los planes.");
            return;
        }

        try {
            Plan encontrado = repository.verPlan(idBuscar);
            List<Plan> resultado = new ArrayList<>();
            if (encontrado != null) {
                resultado.add(encontrado);
            }
            actualizarTabla(resultado);
            labelMensaje.setText("Encontrados: " + resultado.size());
        } catch (SQLException e) {
            labelMensaje.setText("Error: " + e.getMessage());
        }
    }

    @FXML
    private void listarTodoPlanes() {
        textFieldBuscarId.clear();
        actualizarTabla(listaPlanes);
        labelMensaje.setText("Listado completo.");
    }

    @FXML
    private void limpiar() {
        textFieldRut.clear();
        textFieldDvRut.clear();
        textFieldNombreCompleto.clear();
        textFieldTelefono.clear();
        textFieldCorreo.clear();

        textFieldIdPlan.setText(generarId());
        comboBoxNombrePlan.setValue(null);
        textFieldPrecioBase.clear();
        datePickerFechaInicio.setValue(LocalDate.now());
        comboBoxEstado.setValue(Estado.PENDIENTE_DE_PAGO);
        comboBoxTipo.setValue(null);

        comboBoxRenovacion.setValue("Sí");
        textFieldCostoMatricula.clear();
        textFieldPorcentajeDescuento.clear();
        textFieldSesionesEvaluacion.clear();
        comboBoxCuotas.setValue(6);
        textFieldPasesInvitado.clear();

        tableViewPlanes.getSelectionModel().clearSelection();
    }

    // Vuelve a leer la base de datos y refresca la tabla
    private void cargarPlanes() {
        try {
            listaPlanes = repository.verPlanes();
            actualizarTabla(listaPlanes);

            // Busca el número de ID más alto (PLN-0004 -> 4) para seguir desde ahí
            contadorId = 1;
            for (Plan p : listaPlanes) {
                int numero = aEntero(p.getIdPlan().substring(4));
                if (numero >= contadorId) {
                    contadorId = numero + 1;
                }
            }
        } catch (SQLException e) {
            labelMensaje.setText("Error: " + e.getMessage());
        }
    }

    private Plan crearPlan(String idPlan, String tipo) {
        int rut = aEntero(textFieldRut.getText());
        char dv = textFieldDvRut.getText().trim().isEmpty()
                ? '0'
                : Character.toUpperCase(textFieldDvRut.getText().trim().charAt(0));
        String nombreCliente = textFieldNombreCompleto.getText().trim();
        int telefono = aEntero(textFieldTelefono.getText());
        String correo = textFieldCorreo.getText().trim();

        Cliente cliente = new Cliente(rut, dv, nombreCliente, telefono, correo);

        String nombrePlan = comboBoxNombrePlan.getValue() != null ? comboBoxNombrePlan.getValue() : "Plan";
        double precioBase = aDecimal(textFieldPrecioBase.getText());
        LocalDate fechaInicio = datePickerFechaInicio.getValue() != null ? datePickerFechaInicio.getValue() : LocalDate.now();
        Estado estado = comboBoxEstado.getValue() != null ? comboBoxEstado.getValue() : Estado.ACTIVO;

        if (tipo.equalsIgnoreCase("Mensual")) {
            String renovacion = comboBoxRenovacion.getValue() != null ? comboBoxRenovacion.getValue() : "No";
            double matricula = aDecimal(textFieldCostoMatricula.getText());
            return new PlanMensual(idPlan, nombrePlan, precioBase, fechaInicio, cliente, estado, renovacion, matricula);
        } else if (tipo.equalsIgnoreCase("Trimestral")) {
            double descuento = aDecimal(textFieldPorcentajeDescuento.getText());
            int sesiones = aEntero(textFieldSesionesEvaluacion.getText());
            return new PlanTrimestral(idPlan, nombrePlan, precioBase, fechaInicio, cliente, estado, descuento, sesiones);
        } else {
            int cuotas = comboBoxCuotas.getValue() != null ? comboBoxCuotas.getValue() : 1;
            int pases = aEntero(textFieldPasesInvitado.getText());
            return new PlanAnual(idPlan, nombrePlan, precioBase, fechaInicio, cliente, estado, cuotas, pases);
        }
    }

    private void cargarDatosEnFormulario(Plan plan) {
        textFieldIdPlan.setText(plan.getIdPlan());
        comboBoxNombrePlan.setValue(plan.getNombrePlan());
        textFieldPrecioBase.setText(String.valueOf(plan.getPrecioBase()));
        datePickerFechaInicio.setValue(plan.getFechaInicio());
        comboBoxEstado.setValue(plan.getEstado());
        comboBoxTipo.setValue(tipoDePlan(plan));

        Cliente c = plan.getCliente();
        if (c != null) {
            textFieldRut.setText(String.valueOf(c.getRut()));
            textFieldDvRut.setText(String.valueOf(c.getDvRut()));
            textFieldNombreCompleto.setText(c.getNombreCompleto());
            textFieldTelefono.setText(String.valueOf(c.getTelefono()));
            textFieldCorreo.setText(c.getCorreo());
        }

        if (plan instanceof PlanMensual) {
            PlanMensual pm = (PlanMensual) plan;
            comboBoxRenovacion.setValue(pm.getRenovacionAutomatica());
            textFieldCostoMatricula.setText(String.valueOf(pm.getCostoMatricula()));
        } else if (plan instanceof PlanTrimestral) {
            PlanTrimestral pt = (PlanTrimestral) plan;
            textFieldPorcentajeDescuento.setText(String.valueOf(pt.getPorcentajeDescuento()));
            textFieldSesionesEvaluacion.setText(String.valueOf(pt.getSesionesEvaluacion()));
        } else if (plan instanceof PlanAnual) {
            PlanAnual pa = (PlanAnual) plan;
            comboBoxCuotas.setValue(pa.getCuotaSinInteres());
            textFieldPasesInvitado.setText(String.valueOf(pa.getPasesInvitado()));
        }
    }

    private void cambiarCamposTipo(String tipo) {
        vboxMensual.setDisable(!"Mensual".equalsIgnoreCase(tipo));
        vboxTrimestral.setDisable(!"Trimestral".equalsIgnoreCase(tipo));
        vboxAnual.setDisable(!"Anual".equalsIgnoreCase(tipo));
    }

    private void actualizarTabla(List<Plan> planesAMostrar) {
        datosTabla.clear();
        datosTabla.addAll(planesAMostrar);
        labelCantidadPlanes.setText(String.valueOf(listaPlanes.size()));
    }

    private String generarId() {
        return String.format("PLN-%04d", contadorId);
    }

    private String tipoDePlan(Plan plan) {
        if (plan instanceof PlanMensual) {
            return "Mensual";
        } else if (plan instanceof PlanTrimestral) {
            return "Trimestral";
        } else {
            return "Anual";
        }
    }

    private int aEntero(String texto) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (Exception e) {
            return 0;
        }
    }

    private double aDecimal(String texto) {
        try {
            return Double.parseDouble(texto.trim());
        } catch (Exception e) {
            return 0.0;
        }
    }
}
