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
import model.Donacion;
import model.ExpedienteCompleto;

import java.math.BigDecimal;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.*;

public class DonacionesViewController implements Initializable {
    
    // Búsqueda de habitante
    @FXML private TextField searchField;
    @FXML private Button btnBuscar;
    @FXML private TableView<Habitante> tablaHabitantes;
    @FXML private TableColumn<Habitante, Integer> colId;
    @FXML private TableColumn<Habitante, String> colNombre;
    @FXML private TableColumn<Habitante, String> colCurp;
    
    // Resumen e historial
    @FXML private TextArea resumenArea;
    @FXML private TableView<DonacionRow> tablaDonaciones;
    @FXML private TableColumn<DonacionRow, Integer> colIdDonacion;
    @FXML private TableColumn<DonacionRow, String> colFecha;
    @FXML private TableColumn<DonacionRow, String> colDescripcion;
    @FXML private TableColumn<DonacionRow, String> colMonto;
    
    // Formulario
    @FXML private TextArea descripcionArea;
    @FXML private TextField montoField;
    @FXML private DatePicker fechaPicker;
    @FXML private Button btnRegistrar;
    
    private final AppController controller = new AppController();
    private final ObservableList<Habitante> habitantesData = FXCollections.observableArrayList();
    private final ObservableList<DonacionRow> donacionesData = FXCollections.observableArrayList();
    
    private Habitante habitanteSeleccionado;
    
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        configurarTablaHabitantes();
        configurarTablaDonaciones();
        
        fechaPicker.setValue(LocalDate.now());
        resumenArea.setText("Seleccione un habitante para ver su historial de donaciones");
    }
    
    private void configurarTablaHabitantes() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getNombreCompleto()));
        colCurp.setCellValueFactory(new PropertyValueFactory<>("curp"));
        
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
    
    private void configurarTablaDonaciones() {
        colIdDonacion.setCellValueFactory(new PropertyValueFactory<>("id"));
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        colDescripcion.setCellValueFactory(new PropertyValueFactory<>("descripcion"));
        colMonto.setCellValueFactory(new PropertyValueFactory<>("monto"));
        
        tablaDonaciones.setItems(donacionesData);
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
            resumenArea.setText("Seleccione un habitante para ver su historial de donaciones");
            donacionesData.clear();
            btnRegistrar.setDisable(true);
            return;
        }
        
        // Obtener datos
        List<Donacion> donaciones = controller.obtenerDonacionesPorHabitante(habitanteSeleccionado.getId());
        BigDecimal montoTotal = controller.obtenerMontoTotalDonaciones(habitanteSeleccionado.getId());
        int totalDonaciones = donaciones.size();
        
        // Actualizar resumen
        StringBuilder resumen = new StringBuilder();
        resumen.append("═══════════════════════════════════════\n");
        resumen.append("  RESUMEN DE DONACIONES\n");
        resumen.append("═══════════════════════════════════════\n\n");
        resumen.append("Habitante: ").append(habitanteSeleccionado.getNombreCompleto()).append("\n");
        resumen.append("ID: ").append(habitanteSeleccionado.getId()).append("\n\n");
        resumen.append("───────────────────────────────────────\n");
        resumen.append("Total de donaciones: ").append(totalDonaciones).append("\n");
        resumen.append("Monto total donado: $").append(String.format("%.2f", montoTotal)).append("\n");
        resumen.append("───────────────────────────────────────\n\n");
        
        if (totalDonaciones > 0) {
            resumen.append("¡Gracias por su generosidad! 🌟");
        } else {
            resumen.append("Sin donaciones registradas.");
        }
        
        resumenArea.setText(resumen.toString());
        
        // Actualizar tabla
        donacionesData.clear();
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        
        for (Donacion d : donaciones) {
            donacionesData.add(new DonacionRow(
                d.getId(),
                sdf.format(d.getFechaDonacion()),
                d.getDescripcion(),
                "$" + String.format("%.2f", d.getMonto())
            ));
        }
        
        btnRegistrar.setDisable(false);
    }
    
    @FXML
    private void registrarDonacion() {
        if (habitanteSeleccionado == null) {
            return;
        }
        
        // Validaciones
        String descripcion = descripcionArea.getText().trim();
        if (descripcion.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos Incompletos", 
                "La descripción de la donación es obligatoria");
            return;
        }
        
        if (descripcion.length() < 10) {
            mostrarAlerta(Alert.AlertType.WARNING, "Descripción Muy Corta", 
                "La descripción debe tener al menos 10 caracteres");
            return;
        }
        
        String montoTexto = montoField.getText().trim();
        if (montoTexto.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos Incompletos", 
                "El monto de la donación es obligatorio");
            return;
        }
        
        BigDecimal monto;
        try {
            monto = new BigDecimal(montoTexto);
            if (monto.compareTo(BigDecimal.ZERO) <= 0) {
                mostrarAlerta(Alert.AlertType.WARNING, "Monto Inválido", 
                    "El monto debe ser mayor a cero");
                return;
            }
        } catch (NumberFormatException ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Formato Incorrecto", 
                "El monto debe ser un número válido");
            return;
        }
        
        if (fechaPicker.getValue() == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos Incompletos", 
                "Debe seleccionar una fecha de donación");
            return;
        }
        
        // Confirmar registro
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar Donación");
        confirm.setHeaderText(String.format("¿Registrar donación de $%.2f?", monto));
        confirm.setContentText(descripcion.substring(0, Math.min(50, descripcion.length())) + 
                              (descripcion.length() > 50 ? "..." : ""));
        
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            // Obtener expediente ID
            ExpedienteCompleto exp = controller.consultarExpedienteCompleto(habitanteSeleccionado.getId());
            if (exp == null || exp.getExpediente() == null) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", 
                    "No se encontró el expediente del habitante");
                return;
            }
            
            Date fechaDonacion = java.sql.Date.valueOf(fechaPicker.getValue());
            
            Donacion donacion = new Donacion(
                exp.getExpediente().getId(),
                descripcion,
                monto,
                fechaDonacion
            );
            
            boolean exito = controller.registrarDonacion(donacion);
            
            if (exito) {
                mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", 
                    "¡Donación registrada exitosamente!\n\nGracias por su generosidad.");
                
                // Limpiar formulario
                descripcionArea.clear();
                montoField.clear();
                fechaPicker.setValue(LocalDate.now());
                
                // Actualizar vista
                actualizarVista();
            } else {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", 
                    "Error al registrar la donación. Intente nuevamente");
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
    
    // Clase interna para filas de la tabla de donaciones
    public static class DonacionRow {
        private final Integer id;
        private final String fecha;
        private final String descripcion;
        private final String monto;
        
        public DonacionRow(Integer id, String fecha, String descripcion, String monto) {
            this.id = id;
            this.fecha = fecha;
            this.descripcion = descripcion;
            this.monto = monto;
        }
        
        public Integer getId() { return id; }
        public String getFecha() { return fecha; }
        public String getDescripcion() { return descripcion; }
        public String getMonto() { return monto; }
    }
}