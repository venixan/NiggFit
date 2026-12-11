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
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class GimnasioController {

    @FXML private Label labelTitulo;
    @FXML private TextField textFieldRut;
    @FXML private TextField textFieldDvRut;
    @FXML private TextField textFieldNombreCompleto;
    @FXML private TextField textFieldTelefono;
    @FXML private TextField textFieldCorreo;

    @FXML private TextField textFieldIdPlan;
    @FXML private ComboBox<String> comboBoxNombrePlan;
    @FXML private TextField textFieldPrecioBase;
    @FXML private DatePicker datePickerFechaInicio;
    @FXML private ComboBox<Estado> comboBoxEstado;
    @FXML private ComboBox<String> comboBoxTipo;

    @FXML private VBox vboxMensual;
    @FXML private ComboBox<String> comboBoxRenovacion;
    @FXML private TextField textFieldCostoMatricula;

    @FXML private VBox vboxTrimestral;
    @FXML private TextField textFieldPorcentajeDescuento;
    @FXML private TextField textFieldSesionesEvaluacion;

    @FXML private VBox vboxAnual;
    @FXML private ComboBox<Integer> comboBoxCuotas;
    @FXML private TextField textFieldPasesInvitado;

    @FXML private Label labelListadoPlanes;
    @FXML private TextField textFieldBuscarId;
    @FXML private TableView<Plan> tableViewPlanes;
    @FXML private TableColumn<Plan, String> tableColumnIdPlan;
    @FXML private TableColumn<Plan, String> tableColumnNombrePlan;
    @FXML private TableColumn<Plan, String> tableColumnTipo;
    @FXML private TableColumn<Plan, String> tableColumnCliente;
    @FXML private TableColumn<Plan, LocalDate> tableColumnFechaInicio;
    @FXML private TableColumn<Plan, LocalDate> tableColumnFechaTermino;
    @FXML private TableColumn<Plan, Long> tableColumnDiasRestantes;
    @FXML private TableColumn<Plan, String> tableColumnEstado;
    @FXML private TableColumn<Plan, String> tableColumnMontoTotal;
    @FXML private Label labelMensaje;
    @FXML private Label labelCantidadPlanes;

    private List<Plan> listaPlanes = new ArrayList<>();
    private ObservableList<Plan> datosTabla = FXCollections.observableArrayList();
    private int contadorId = 1;
    private PlanRepository repository = new PlanRepository();

    @FXML
    public void initialize() {
        // Cargo opciones iniciales en los ComboBox
        comboBoxNombrePlan.getItems().addAll("Plan Base", "Plan Full", "Plan Black");
        comboBoxEstado.getItems().addAll(Estado.values());
        comboBoxEstado.setValue(Estado.ACTIVO);
        comboBoxTipo.getItems().addAll("Mensual", "Trimestral", "Anual");
        comboBoxRenovacion.getItems().addAll("Sí", "No");
        comboBoxRenovacion.setValue("Sí");
        comboBoxCuotas.getItems().addAll(1, 3, 6, 12);
        comboBoxCuotas.setValue(6);
        datePickerFechaInicio.setValue(LocalDate.now());

        configurarTabla();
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
            }
        });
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

    @FXML
    private void registrarPlan() {
        String tipo = comboBoxTipo.getValue();
        if (tipo == null) {
            labelMensaje.setText("Elige un tipo de plan primero.");
            return;
        }

        String id = textFieldIdPlan.getText().isEmpty() ? generarId() : textFieldIdPlan.getText();
        Plan plan = crearPlan(id, tipo);
        try {
            if (repository.agregarPlan(plan)) {
                cargarPlanes();
                limpiar();
                labelMensaje.setText("Plan " + id + " registrado.");
            } else {
                labelMensaje.setText("No se pudo registrar. Revisa los datos y la consola.");
            }
        } catch (SQLException e) {
            labelMensaje.setText("Error: " + e.getMessage());
        }
    }

    @FXML
    private void modificarPlan() {
        Plan seleccionado = tableViewPlanes.getSelectionModel().getSelectedItem();
        String idBuscado = seleccionado != null ? seleccionado.getIdPlan() : textFieldIdPlan.getText();

        for (int i = 0; i < listaPlanes.size(); i++) {
            if (listaPlanes.get(i).getIdPlan().equalsIgnoreCase(idBuscado)) {
                String tipo = comboBoxTipo.getValue() != null ? comboBoxTipo.getValue() : tipoDePlan(listaPlanes.get(i));
                Plan editado = crearPlan(idBuscado, tipo);
                try {
                    if (repository.modificarPlan(editado)) {
                        cargarPlanes();
                        labelMensaje.setText("Plan " + idBuscado + " modificado.");
                    } else {
                        labelMensaje.setText("No se pudo modificar. Revisa la consola.");
                    }
                } catch (SQLException e) {
                    labelMensaje.setText("Error: " + e.getMessage());
                }
                return;
            }
        }
        labelMensaje.setText("Selecciona un plan en la tabla para modificar.");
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
                cargarPlanes();
                limpiar();
                labelMensaje.setText("Plan eliminado.");
            } else {
                labelMensaje.setText("No se pudo eliminar. Revisa la consola.");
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
        comboBoxEstado.setValue(Estado.ACTIVO);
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
            textFieldCorreo.setText(c.getCorreoElectronico());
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
