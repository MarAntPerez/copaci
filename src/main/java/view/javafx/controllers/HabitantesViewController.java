package view.javafx.controllers;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import controller.AppController;
import model.Habitante;

import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controlador para la vista de gestión de habitantes
 * Versión actualizada sin campo de beneficiario
 */
public class HabitantesViewController implements Initializable {
    
    // ==================== CAMPOS DE BÚSQUEDA ====================
    @FXML
    private TextField searchField;
    
    @FXML
    private Button btnBuscar;
    
    // ==================== TABLA ====================
    @FXML
    private TableView<Habitante> tablaHabitantes;
    
    @FXML
    private TableColumn<Habitante, Integer> colId;
    
    @FXML
    private TableColumn<Habitante, String> colNombre;
    
    @FXML
    private TableColumn<Habitante, String> colCurp;
    
    @FXML
    private TableColumn<Habitante, Date> colFechaNacimiento;
    
    @FXML
    private TableColumn<Habitante, String> colDireccion;
    
    @FXML
    private TableColumn<Habitante, String> colTelefono;
    
    // ==================== FORMULARIO ====================
    @FXML
    private TextField txtNombre;
    
    @FXML
    private TextField txtPaterno;
    
    @FXML
    private TextField txtMaterno;
    
    @FXML
    private TextField txtCurp;
    
    @FXML
    private DatePicker dateFechaNacimiento;
    
    @FXML
    private TextField txtLugarNacimiento;
    
    @FXML
    private TextField txtDireccion;
    
    @FXML
    private TextField txtDivision;
    
    @FXML
    private TextField txtManzana;
    
    @FXML
    private TextField txtTelefono;
    
    @FXML
    private TextField txtCertificado;
    
    @FXML
    private RadioButton radioHombre;
    
    @FXML
    private RadioButton radioMujer;
    
    @FXML
    private ToggleGroup grupoSexo;
    
    @FXML
    private RadioButton radioOriginarioSi;
    
    @FXML
    private RadioButton radioOriginarioNo;
    
    @FXML
    private ToggleGroup grupoOriginario;
    
    @FXML
    private ComboBox<String> comboEstadoCivil;
    
    @FXML
    private ComboBox<String> comboGradoEstudios;
    
    @FXML
    private Button btnGuardar;
    
    @FXML
    private Button btnLimpiar;
    
    // ==================== VARIABLES ====================
    private final AppController controller = new AppController();
    private final ObservableList<Habitante> habitantesData = FXCollections.observableArrayList();
    
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        configurarTabla();
        configurarComboBoxes();
        configurarBusqueda();
    }
    
    /**
     * Configura las columnas de la tabla
     */
    private void configurarTabla() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getNombreCompleto())
        );
        colCurp.setCellValueFactory(new PropertyValueFactory<>("curp"));
        colFechaNacimiento.setCellValueFactory(new PropertyValueFactory<>("fechaNacimiento"));
        colDireccion.setCellValueFactory(new PropertyValueFactory<>("direccion"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        
        // Formatear fecha
        colFechaNacimiento.setCellFactory(column -> new TableCell<Habitante, Date>() {
            private SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy");
            
            @Override
            protected void updateItem(Date item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(format.format(item));
                }
            }
        });
        
        tablaHabitantes.setItems(habitantesData);
        
        // Listener para selección
        tablaHabitantes.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldSelection, newSelection) -> {
                if (newSelection != null) {
                    cargarDatosEnFormulario(newSelection);
                }
            }
        );
    }
    
    /**
     * Configura los ComboBox
     */
    private void configurarComboBoxes() {
        comboEstadoCivil.setItems(FXCollections.observableArrayList(
            "Soltero/a", "Casado/a", "Viudo/a", "Separado/a"
        ));
        
        comboGradoEstudios.setItems(FXCollections.observableArrayList(
            "Ninguno",
            "Educación básica (preescolar, primaria o secundaria)",
            "Educación media (Bachillerato)",
            "Educación superior (Licenciatura, Técnica o Postgrado)"
        ));
    }
    
    /**
     * Configura la búsqueda con Enter
     */
    private void configurarBusqueda() {
        searchField.setOnAction(e -> buscarHabitantes());
    }
    
    /**
     * Carga todos los habitantes
     */
    @FXML
    private void cargarTodosHabitantes() {
        buscarHabitantes("");
    }
    
    /**
     * Busca habitantes por término de búsqueda
     */
    @FXML
    private void buscarHabitantes() {
        String termino = searchField.getText().trim();
        buscarHabitantes(termino);
    }
    
    private void buscarHabitantes(String termino) {
        habitantesData.clear();
        List<Habitante> resultados = controller.buscarHabitantes(termino);
        habitantesData.addAll(resultados);
    }
    
    /**
     * Guarda o actualiza un habitante
     */
    @FXML
    private void guardarHabitante() {
        // Validar campos obligatorios
        if (!validarCampos()) {
            return;
        }
        
        try {
            // Crear objeto Habitante
            Habitante habitante = new Habitante();
            habitante.setNombre(txtNombre.getText().trim());
            habitante.setApellidoPaterno(txtPaterno.getText().trim());
            habitante.setApellidoMaterno(txtMaterno.getText().trim());
            habitante.setCurp(txtCurp.getText().trim().toUpperCase());
            habitante.setFechaNacimiento(java.sql.Date.valueOf(dateFechaNacimiento.getValue()));
            habitante.setLugarNacimiento(txtLugarNacimiento.getText().trim());
            habitante.setDireccion(txtDireccion.getText().trim());
            habitante.setDivision(txtDivision.getText().trim());
            habitante.setManzana(txtManzana.getText().trim());
            habitante.setTelefono(txtTelefono.getText().trim());
            habitante.setCeritificadoComuneroNo(txtCertificado.getText().trim());
            habitante.setSexo(radioHombre.isSelected() ? "H" : "M");
            habitante.setOriginario(radioOriginarioSi.isSelected());
            habitante.setEstadoCivil(comboEstadoCivil.getValue());
            habitante.setGradoEstudios(comboGradoEstudios.getValue());
            // Campo de beneficiario eliminado
            habitante.setBeneficiario("No aplica"); // Valor por defecto
            
            // Guardar en BD
            boolean exito = controller.registrarHabitante(habitante);
            
            if (exito) {
                mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", 
                    "Habitante registrado exitosamente", 
                    "El expediente ha sido creado automáticamente.");
                limpiarFormulario();
            } else {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", 
                    "No se pudo registrar el habitante", 
                    "Verifique que la CURP no esté duplicada.");
            }
            
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", 
                "Error al guardar", e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Valida los campos del formulario
     */
    private boolean validarCampos() {
        StringBuilder errores = new StringBuilder();
        
        if (txtNombre.getText().trim().isEmpty()) {
            errores.append("• El nombre es obligatorio\n");
        }
        
        if (txtPaterno.getText().trim().isEmpty()) {
            errores.append("• El apellido paterno es obligatorio\n");
        }
        
        if (txtCurp.getText().trim().isEmpty()) {
            errores.append("• El CURP es obligatorio\n");
        } else {
            // Validar formato CURP
            String curp = txtCurp.getText().trim().toUpperCase();
            if (!curp.matches("^[A-Z]{4}\\d{6}[HM][A-Z]{5}[A-Z\\d]{2}$")) {
                errores.append("• El CURP tiene formato inválido\n");
            }
        }
        
        if (dateFechaNacimiento.getValue() == null) {
            errores.append("• La fecha de nacimiento es obligatoria\n");
        }
        
        if (txtLugarNacimiento.getText().trim().isEmpty()) {
            errores.append("• El lugar de nacimiento es obligatorio\n");
        }
        
        if (txtDireccion.getText().trim().isEmpty()) {
            errores.append("• La dirección es obligatoria\n");
        }
        
        if (txtTelefono.getText().trim().isEmpty()) {
            errores.append("• El teléfono es obligatorio\n");
        } else if (!txtTelefono.getText().trim().matches("^\\d{10}$")) {
            errores.append("• El teléfono debe tener 10 dígitos\n");
        }
        
        if (!radioHombre.isSelected() && !radioMujer.isSelected()) {
            errores.append("• Debe seleccionar el sexo\n");
        }
        
        if (!radioOriginarioSi.isSelected() && !radioOriginarioNo.isSelected()) {
            errores.append("• Debe indicar si es originario de Amalaya\n");
        }
        
        if (comboEstadoCivil.getValue() == null) {
            errores.append("• Debe seleccionar el estado civil\n");
        }
        
        if (comboGradoEstudios.getValue() == null) {
            errores.append("• Debe seleccionar el grado de estudios\n");
        }
        
        if (errores.length() > 0) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos Incompletos", 
                "Por favor complete los siguientes campos:", errores.toString());
            return false;
        }
        
        return true;
    }
    
    /**
     * Limpia todos los campos del formulario
     */
    @FXML
    private void limpiarFormulario() {
        txtNombre.clear();
        txtPaterno.clear();
        txtMaterno.clear();
        txtCurp.clear();
        dateFechaNacimiento.setValue(null);
        txtLugarNacimiento.clear();
        txtDireccion.clear();
        txtDivision.clear();
        txtManzana.clear();
        txtTelefono.clear();
        txtCertificado.clear();
        grupoSexo.selectToggle(null);
        grupoOriginario.selectToggle(null);
        comboEstadoCivil.setValue(null);
        comboGradoEstudios.setValue(null);
        
        tablaHabitantes.getSelectionModel().clearSelection();
    }
    
    /**
     * Carga los datos de un habitante en el formulario
     */
    private void cargarDatosEnFormulario(Habitante h) {
        txtNombre.setText(h.getNombre());
        txtPaterno.setText(h.getApellidoPaterno());
        txtMaterno.setText(h.getApellidoMaterno());
        txtCurp.setText(h.getCurp());
        
        if (h.getFechaNacimiento() != null) {
            dateFechaNacimiento.setValue(
                new java.sql.Date(h.getFechaNacimiento().getTime()).toLocalDate()
            );
        }
        
        txtLugarNacimiento.setText(h.getLugarNacimiento());
        txtDireccion.setText(h.getDireccion());
        txtDivision.setText(h.getDivision());
        txtManzana.setText(h.getManzana());
        txtTelefono.setText(h.getTelefono());
        txtCertificado.setText(h.getCeritificadoComuneroNo());
        
        if ("H".equals(h.getSexo())) {
            radioHombre.setSelected(true);
        } else if ("M".equals(h.getSexo())) {
            radioMujer.setSelected(true);
        }
        
        if (h.getOriginario()) {
            radioOriginarioSi.setSelected(true);
        } else {
            radioOriginarioNo.setSelected(true);
        }
        
        comboEstadoCivil.setValue(h.getEstadoCivil());
        comboGradoEstudios.setValue(h.getGradoEstudios());
        // Campo de beneficiario eliminado
    }
    
    /**
     * Muestra una alerta
     */
    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String header, String contenido) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(header);
        alert.setContentText(contenido);
        alert.showAndWait();
    }
}