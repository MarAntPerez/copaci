package view.javafx.controllers;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import controller.AppController;
import model.Habitante;
import model.EstadoObligaciones;
import model.FaenaPorMes;
import model.Faena;

import java.net.URL;
import java.time.LocalDate;
import java.util.*;

public class FaenasViewController implements Initializable {
    
    // Búsqueda de habitante
    @FXML private TextField searchField;
    @FXML private Button btnBuscar;
    @FXML private TableView<Habitante> tablaHabitantes;
    @FXML private TableColumn<Habitante, Integer> colId;
    @FXML private TableColumn<Habitante, String> colNombre;
    @FXML private TableColumn<Habitante, String> colCurp;
    @FXML private TableColumn<Habitante, Integer> colEdad;
    
    // Labels de estadísticas
    @FXML private Label lblFaenasEsperadas;
    @FXML private Label lblFaenasRealizadas;
    @FXML private Label lblFaenasPendientes;
    @FXML private Label lblPorcentaje;
    @FXML private Label lblEstadoGeneral;
    
    // Tabla de meses
    @FXML private TableView<MesRow> tablaMeses;
    @FXML private TableColumn<MesRow, Integer> colAnio;
    @FXML private TableColumn<MesRow, String> colMes;
    @FXML private TableColumn<MesRow, String> colEstado;
    @FXML private TableColumn<MesRow, String> colTipo;
    @FXML private TableColumn<MesRow, String> colDetalle;
    
    // Formulario
    @FXML private TextField nombreFaenaField;
    @FXML private TextArea descripcionArea;
    @FXML private RadioButton horasRadio;
    @FXML private RadioButton cuotaRadio;
    @FXML private Spinner<Integer> horasSpinner;
    @FXML private TextField cuotaField;
    @FXML private Spinner<Integer> cantidadSpinner;
    @FXML private DatePicker fechaPicker;
    @FXML private TextArea infoMesesArea;
    @FXML private Button btnPagarTodas;
    @FXML private Button btnRegistrar;
    
    private ToggleGroup tipoGroup;
    private final AppController controller = new AppController();
    private final ObservableList<Habitante> habitantesData = FXCollections.observableArrayList();
    private final ObservableList<MesRow> mesesData = FXCollections.observableArrayList();
    
    private Habitante habitanteSeleccionado;
    private EstadoObligaciones estadoActual;
    private Map<String, FaenaPorMes> faenasPorMes;
    
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        configurarTablaHabitantes();
        configurarTablaMeses();
        configurarFormulario();
        configurarListeners();
        
        actualizarEstadisticas(null);
        lblEstadoGeneral.setText("Seleccione un habitante para ver su resumen");
        infoMesesArea.setText("Configure tipo y cantidad");
    }
    
    private void configurarTablaHabitantes() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getNombreCompleto()));
        colCurp.setCellValueFactory(new PropertyValueFactory<>("curp"));
        
        // Calcular edad manualmente
        colEdad.setCellValueFactory(cellData -> {
            Habitante h = cellData.getValue();
            Integer edad = 0;
            if (h.getFechaNacimiento() != null) {
                Calendar hoy = Calendar.getInstance();
                Calendar nacimiento = Calendar.getInstance();
                nacimiento.setTime(h.getFechaNacimiento());
                edad = hoy.get(Calendar.YEAR) - nacimiento.get(Calendar.YEAR);
                if (hoy.get(Calendar.DAY_OF_YEAR) < nacimiento.get(Calendar.DAY_OF_YEAR)) {
                    edad--;
                }
            }
            return new javafx.beans.property.SimpleObjectProperty<>(edad);
        });
        
        tablaHabitantes.setItems(habitantesData);
        
        tablaHabitantes.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldSelection, newSelection) -> {
                if (newSelection != null) {
                    seleccionarHabitante(newSelection);
                }
            }
        );
        
        searchField.setOnAction(e -> buscarHabitantes());
    }
    
    private void configurarTablaMeses() {
        colAnio.setCellValueFactory(new PropertyValueFactory<>("anio"));
        colMes.setCellValueFactory(new PropertyValueFactory<>("mes"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colDetalle.setCellValueFactory(new PropertyValueFactory<>("detalle"));
        
        tablaMeses.setItems(mesesData);
    }
    
    private void configurarFormulario() {
        tipoGroup = new ToggleGroup();
        horasRadio.setToggleGroup(tipoGroup);
        cuotaRadio.setToggleGroup(tipoGroup);
        
        horasSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 24, 0));
        cantidadSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 50, 1));
        fechaPicker.setValue(LocalDate.now());
    }
    
    private void configurarListeners() {
        horasRadio.selectedProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) {
                horasSpinner.setDisable(false);
                cuotaField.setDisable(true);
                cuotaField.clear();
            }
            actualizarCalculos();
        });
        
        cuotaRadio.selectedProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) {
                horasSpinner.setDisable(true);
                cuotaField.setDisable(false);
            }
            actualizarCalculos();
        });
        
        horasSpinner.valueProperty().addListener((obs, oldVal, newVal) -> actualizarCalculos());
        cuotaField.textProperty().addListener((obs, oldVal, newVal) -> actualizarCalculos());
        cantidadSpinner.valueProperty().addListener((obs, oldVal, newVal) -> actualizarCalculos());
    }
    
    @FXML
    private void buscarHabitantes() {
        String termino = searchField.getText().trim();
        habitantesData.clear();
        List<Habitante> resultados = controller.buscarHabitantes(termino);
        habitantesData.addAll(resultados);
    }
    
    private void seleccionarHabitante(Habitante habitante) {
        this.habitanteSeleccionado = habitante;
        actualizarVista();
    }
    
    private void actualizarVista() {
        if (habitanteSeleccionado == null) {
            actualizarEstadisticas(null);
            lblEstadoGeneral.setText("Seleccione un habitante para ver su resumen");
            mesesData.clear();
            btnRegistrar.setDisable(true);
            btnPagarTodas.setDisable(true);
            return;
        }
        
        estadoActual = controller.obtenerEstadoObligaciones(habitanteSeleccionado.getId());
        faenasPorMes = controller.obtenerFaenasPorMes(habitanteSeleccionado.getId());
        
        if (estadoActual == null) {
            return;
        }
        
        actualizarEstadisticas(estadoActual);
        
        if (!estadoActual.aplicanObligaciones()) {
            lblEstadoGeneral.setText("⚠️ Este habitante es menor de 18 años y no tiene obligaciones de faena");
            btnRegistrar.setDisable(true);
            btnPagarTodas.setDisable(true);
            return;
        }
        
        // Actualizar mensaje de estado
        String nombre = habitanteSeleccionado.getNombreCompleto();
        if (estadoActual.tieneFaenasPendientes()) {
            lblEstadoGeneral.setText("📌 " + nombre + " tiene faenas pendientes por completar");
        } else {
            lblEstadoGeneral.setText("✅ " + nombre + " está al corriente con sus faenas");
        }
        
        actualizarTablaMeses();
        actualizarCalculos();
        
        btnRegistrar.setDisable(false);
        btnPagarTodas.setDisable(!estadoActual.tieneFaenasPendientes());
    }
    
    private void actualizarEstadisticas(EstadoObligaciones estado) {
        if (estado == null || !estado.aplicanObligaciones()) {
            lblFaenasEsperadas.setText("--");
            lblFaenasRealizadas.setText("--");
            lblFaenasPendientes.setText("--");
            lblPorcentaje.setText("--");
            return;
        }
        
        int esperadas = estado.getFaenasEsperadas();
        int realizadas = estado.getFaenasRealizadas();
        int pendientes = esperadas - realizadas;
        double porcentaje = esperadas > 0 ? ((double) realizadas / esperadas) * 100 : 0;
        
        lblFaenasEsperadas.setText(String.valueOf(esperadas));
        lblFaenasRealizadas.setText(String.valueOf(realizadas));
        lblFaenasPendientes.setText(String.valueOf(pendientes));
        lblPorcentaje.setText(String.format("%.1f%%", porcentaje));
        
        // Cambiar estilo según el porcentaje
        lblPorcentaje.getStyleClass().removeAll("stat-value-success", "stat-value-warning", "stat-value-danger");
        if (porcentaje >= 80) {
            lblPorcentaje.getStyleClass().add("stat-value-success");
        } else if (porcentaje >= 50) {
            lblPorcentaje.getStyleClass().add("stat-value-warning");
        } else {
            lblPorcentaje.getStyleClass().add("stat-value-danger");
        }
    }
    
    private void actualizarTablaMeses() {
        mesesData.clear();
        
        if (!estadoActual.aplicanObligaciones()) {
            return;
        }
        
        Calendar hoy = Calendar.getInstance();
        int anioActual = hoy.get(Calendar.YEAR);
        int mesActual = hoy.get(Calendar.MONTH) + 1;
        
        int mesInicio = estadoActual.getMesInicioObligaciones();
        int anioInicio = estadoActual.getAnioInicioObligaciones();
        
        Calendar mesIterador = Calendar.getInstance();
        mesIterador.set(anioInicio, mesInicio - 1, 1);
        
        while (mesIterador.get(Calendar.YEAR) < anioActual
                || (mesIterador.get(Calendar.YEAR) == anioActual
                && mesIterador.get(Calendar.MONTH) + 1 <= mesActual)) {
            
            int anio = mesIterador.get(Calendar.YEAR);
            int mes = mesIterador.get(Calendar.MONTH) + 1;
            
            String clave = anio + "-" + mes;
            FaenaPorMes faenaMes = faenasPorMes.getOrDefault(
                clave, new FaenaPorMes(anio, mes)
            );
            
            String nombreMes = faenaMes.getNombreMes();
            String estadoStr = faenaMes.isCompletada() ? "✓ Completa" : "⚠ Pendiente";
            String tipo = faenaMes.isCompletada() ? faenaMes.getTipoParticipacion() : "-";
            String detalle = faenaMes.isCompletada() ? faenaMes.getEstadoTexto() : "-";
            
            mesesData.add(new MesRow(anio, nombreMes, estadoStr, tipo, detalle));
            
            mesIterador.add(Calendar.MONTH, 1);
        }
    }
    
    private void actualizarCalculos() {
        if (estadoActual == null || faenasPorMes == null) {
            return;
        }
        
        boolean esHoras = horasRadio.isSelected();
        boolean esCuota = cuotaRadio.isSelected();
        
        if (!esHoras && !esCuota) {
            infoMesesArea.setText("📝 Seleccione el tipo de participación:\n\n• Trabajo presencial: registre las horas trabajadas\n• Pago en efectivo: ingrese la cuota (mínimo $100)");
            return;
        }
        
        int cantidad = cantidadSpinner.getValue();
        
        StringBuilder info = new StringBuilder();
        info.append("📋 VISTA PREVIA DEL REGISTRO\n");
        info.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n\n");
        info.append("Se registrarán ").append(cantidad).append(" faena(s) en los siguientes meses:\n\n");
        
        Calendar hoy = Calendar.getInstance();
        int anioActual = hoy.get(Calendar.YEAR);
        int mesActual = hoy.get(Calendar.MONTH) + 1;
        
        int mesInicio = estadoActual.getMesInicioObligaciones();
        int anioInicio = estadoActual.getAnioInicioObligaciones();
        
        int porRegistrar = cantidad;
        Calendar mesIterador = Calendar.getInstance();
        mesIterador.set(anioInicio, mesInicio - 1, 1);
        
        int contador = 1;
        while ((mesIterador.get(Calendar.YEAR) < anioActual
                || (mesIterador.get(Calendar.YEAR) == anioActual
                && mesIterador.get(Calendar.MONTH) + 1 <= mesActual))
                && porRegistrar > 0) {
            
            int anio = mesIterador.get(Calendar.YEAR);
            int mes = mesIterador.get(Calendar.MONTH) + 1;
            String clave = anio + "-" + mes;
            
            FaenaPorMes faenaMes = faenasPorMes.getOrDefault(
                clave, new FaenaPorMes(anio, mes)
            );
            
            if (!faenaMes.isCompletada()) {
                info.append(String.format("%d. %s %d\n", contador, faenaMes.getNombreMes(), anio));
                porRegistrar--;
                contador++;
            }
            
            mesIterador.add(Calendar.MONTH, 1);
        }
        
        if (porRegistrar > 0) {
            info.append("\n⚠️ ADVERTENCIA: Sobran ").append(porRegistrar)
                .append(" faena(s) (el habitante ya está al corriente)");
        }
        
        info.append("\n\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        
        if (esHoras) {
            int horas = horasSpinner.getValue();
            info.append("💼 Tipo: Trabajo Presencial\n");
            info.append("⏰ Horas por mes: ").append(horas).append(" hrs");
        } else if (esCuota) {
            String montoTexto = cuotaField.getText().trim();
            if (!montoTexto.isEmpty()) {
                try {
                    int monto = Integer.parseInt(montoTexto);
                    info.append("💰 Tipo: Pago en Efectivo\n");
                    info.append("💵 Cuota por mes: $").append(monto);
                    if (monto < 100) {
                        info.append("\n\n⚠️ La cuota mínima es de $100");
                    }
                } catch (NumberFormatException ex) {
                    info.append("⚠️ Ingrese un monto válido");
                }
            }
        }
        
        infoMesesArea.setText(info.toString());
    }
    
    @FXML
    private void registrarFaenas() {
        if (habitanteSeleccionado == null || estadoActual == null) {
            return;
        }
        
        String nombreFaena = nombreFaenaField.getText().trim();
        String descripcion = descripcionArea.getText().trim();
        
        if (nombreFaena.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos Incompletos", 
                "Debe proporcionar un nombre para la faena");
            return;
        }
        
        if (!horasRadio.isSelected() && !cuotaRadio.isSelected()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos Incompletos", 
                "Debe seleccionar el tipo de participación");
            return;
        }
        
        if (fechaPicker.getValue() == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos Incompletos", 
                "Debe seleccionar una fecha de registro");
            return;
        }
        
        int horas = 0;
        int cuota = 0;
        
        if (horasRadio.isSelected()) {
            horas = horasSpinner.getValue();
            if (horas <= 0) {
                mostrarAlerta(Alert.AlertType.WARNING, "Datos Inválidos", 
                    "Debe registrar al menos 1 hora de trabajo");
                return;
            }
        } else {
            try {
                cuota = Integer.parseInt(cuotaField.getText().trim());
                if (cuota < 100) {
                    mostrarAlerta(Alert.AlertType.WARNING, "Datos Inválidos", 
                        "La cuota mínima es de $100");
                    return;
                }
            } catch (NumberFormatException e) {
                mostrarAlerta(Alert.AlertType.WARNING, "Datos Inválidos", 
                    "Ingrese un monto válido para la cuota");
                return;
            }
        }
        
        int cantidad = cantidadSpinner.getValue();
        Date fechaRegistro = java.sql.Date.valueOf(fechaPicker.getValue());
        
        boolean exito = controller.registrarFaenasProgresivas(
            habitanteSeleccionado.getId(),
            nombreFaena,
            descripcion,
            cantidad,
            horas,
            cuota,
            fechaRegistro
        );
        
        if (exito) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", 
                "Faena(s) registrada(s) exitosamente");
            
            nombreFaenaField.clear();
            descripcionArea.clear();
            tipoGroup.selectToggle(null);
            horasSpinner.getValueFactory().setValue(0);
            cuotaField.clear();
            cantidadSpinner.getValueFactory().setValue(1);
            fechaPicker.setValue(LocalDate.now());
            
            actualizarVista();
        } else {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", 
                "No se pudo registrar la faena");
        }
    }
    
    @FXML
    private void pagarTodas() {
        if (habitanteSeleccionado == null || estadoActual == null) {
            return;
        }
        
        int pendientes = estadoActual.getFaenasEsperadas() - estadoActual.getFaenasRealizadas();
        
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar Pago Masivo");
        confirm.setHeaderText("Pagar todas las faenas pendientes");
        confirm.setContentText(String.format(
            "Se registrarán %d faena(s) pendiente(s) con cuota de $100 por mes.\n\n" +
            "¿Desea continuar?", pendientes));
        
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            boolean exito = controller.registrarFaenasProgresivas(
                habitanteSeleccionado.getId(),
                "Pago de faena",
                "Pago masivo de faenas pendientes",
                pendientes,
                0,
                100,
                new Date()
            );
            
            if (exito) {
                mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", 
                    "Todas las faenas pendientes han sido pagadas");
                actualizarVista();
            } else {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", 
                    "No se pudieron registrar todas las faenas");
            }
        }
    }
    
    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
    
    // Clase interna para filas de la tabla de meses
    public static class MesRow {
        private final Integer anio;
        private final String mes;
        private final String estado;
        private final String tipo;
        private final String detalle;
        
        public MesRow(Integer anio, String mes, String estado, String tipo, String detalle) {
            this.anio = anio;
            this.mes = mes;
            this.estado = estado;
            this.tipo = tipo;
            this.detalle = detalle;
        }
        
        public Integer getAnio() { return anio; }
        public String getMes() { return mes; }
        public String getEstado() { return estado; }
        public String getTipo() { return tipo; }
        public String getDetalle() { return detalle; }
    }
}