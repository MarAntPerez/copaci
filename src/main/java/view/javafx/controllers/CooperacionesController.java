package view.javafx.controllers;

import controller.AppController;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import model.*;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import controller.CooperacionesPorBimestre;

/**
 * Controlador para la gestión de cooperaciones
 */
public class CooperacionesController implements Initializable {
    
    // ==================== COMPONENTES FXML ====================
    
    // Búsqueda y selección
    @FXML private TextField searchField;
    @FXML private Button btnBuscar;
    @FXML private TableView<Habitante> tablaHabitantes;
    @FXML private TableColumn<Habitante, Integer> colId;
    @FXML private TableColumn<Habitante, String> colNombre;
    @FXML private TableColumn<Habitante, String> colCurp;
    @FXML private Label lblHabitanteSeleccionado;
    
    // Resumen
    @FXML private TextArea resumenArea;
    
    // Tabla de bimestres
    @FXML private TableView<BimestreRow> tablaBimestres;
    @FXML private TableColumn<BimestreRow, Integer> colAnio;
    @FXML private TableColumn<BimestreRow, String> colBimestre;
    @FXML private TableColumn<BimestreRow, String> colCastillo;
    @FXML private TableColumn<BimestreRow, String> colMusica;
    @FXML private TableColumn<BimestreRow, String> colPaseo;
    @FXML private TableColumn<BimestreRow, String> colEstado;
    
    // Formulario
    @FXML private CheckBox chkDescuento;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private Spinner<Integer> spnCantidad;
    @FXML private Label lblMontoUnitario;
    @FXML private Label lblMontoTotal;
    @FXML private DatePicker dpFechaPago;
    @FXML private VBox vboxDescripcion;
    @FXML private TextField txtDescripcion;
    @FXML private TextArea txtInfoPago;
    @FXML private Button btnPagarTodo;
    @FXML private Button btnRegistrar;
    
    // ==================== VARIABLES DE INSTANCIA ====================
    
    private final AppController controller = new AppController();
    private Habitante habitanteSeleccionado;
    private EstadoObligaciones estadoActual;
    private Map<String, CooperacionesPorBimestre> cooperacionesPorBimestre;
    private ObservableList<Habitante> habitantesData = FXCollections.observableArrayList();
    private ObservableList<BimestreRow> bimestresData = FXCollections.observableArrayList();
    
    // ==================== INICIALIZACIÓN ====================
    
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        configurarTablaHabitantes();
        configurarTablaBimestres();
        configurarFormulario();
        configurarListeners();
        
        // Establecer fecha actual
        dpFechaPago.setValue(LocalDate.now());
    }
    
    /**
     * Configura las columnas y el comportamiento de la tabla de habitantes
     */
    private void configurarTablaHabitantes() {
        colId.setCellValueFactory(cellData -> 
            new SimpleIntegerProperty(cellData.getValue().getId()).asObject());
        
        colNombre.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getNombreCompleto()));
        
        colCurp.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getCurp()));
        
        tablaHabitantes.setItems(habitantesData);
        
        // Centrar contenido de ID
        colId.setStyle("-fx-alignment: CENTER;");
        
        // Listener de selección
        tablaHabitantes.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldSelection, newSelection) -> {
                if (newSelection != null) {
                    seleccionarHabitante(newSelection);
                }
            }
        );
    }
    
    /**
     * Configura las columnas y el comportamiento de la tabla de bimestres
     */
    private void configurarTablaBimestres() {
        colAnio.setCellValueFactory(cellData -> 
            new SimpleIntegerProperty(cellData.getValue().getAnio()).asObject());
        
        colBimestre.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getBimestre()));
        
        colCastillo.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getCastillo()));
        
        colMusica.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getMusica()));
        
        colPaseo.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getPaseo()));
        
        colEstado.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getEstado()));
        
        tablaBimestres.setItems(bimestresData);
        
        // Centrar todas las columnas
        colAnio.setStyle("-fx-alignment: CENTER;");
        colBimestre.setStyle("-fx-alignment: CENTER;");
        colCastillo.setStyle("-fx-alignment: CENTER;");
        colMusica.setStyle("-fx-alignment: CENTER;");
        colPaseo.setStyle("-fx-alignment: CENTER;");
        colEstado.setStyle("-fx-alignment: CENTER;");
    }
    
    /**
     * Configura los valores iniciales del formulario
     */
    private void configurarFormulario() {
        // Seleccionar primer tipo por defecto
        cmbTipo.getSelectionModel().selectFirst();
        
        // Configurar spinner
        spnCantidad.setValueFactory(
            new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 50, 1)
        );
        
        // Inicializar texto de resumen
        resumenArea.setText("Seleccione un habitante para ver su resumen");
    }
    
    /**
     * Configura los listeners de los componentes del formulario
     */
    private void configurarListeners() {
        // Listener del tipo de cooperación
        cmbTipo.valueProperty().addListener((obs, oldVal, newVal) -> {
            // Mostrar/ocultar descripción para "Otros"
            boolean esOtros = "Otros".equals(newVal);
            vboxDescripcion.setVisible(esOtros);
            vboxDescripcion.setManaged(esOtros);
            
            actualizarCalculos();
        });
        
        // Listener del spinner de cantidad
        spnCantidad.valueProperty().addListener((obs, oldVal, newVal) -> {
            actualizarCalculos();
        });
        
        // Listener del descuento
        chkDescuento.selectedProperty().addListener((obs, oldVal, newVal) -> {
            actualizarVista();
            actualizarCalculos();
        });
        
        // Listener del campo de búsqueda (buscar al presionar Enter)
        searchField.setOnAction(e -> buscarHabitante());
    }
    
    // ==================== MÉTODOS DE ACCIÓN ====================
    
    /**
     * Busca habitantes según el criterio de búsqueda
     */
    @FXML
    private void buscarHabitante() {
        String criterio = searchField.getText().trim();
        List<Habitante> resultados = controller.buscarHabitantes(criterio);
        
        habitantesData.clear();
        habitantesData.addAll(resultados);
        
        if (resultados.isEmpty()) {
            mostrarAlerta(Alert.AlertType.INFORMATION, 
                "Sin Resultados", 
                "No se encontraron habitantes con ese criterio.");
        }
    }
    
    /**
     * Selecciona un habitante y actualiza toda la vista
     */
    /**
 * Selecciona un habitante y actualiza toda la vista
 */
private void seleccionarHabitante(Habitante habitante) {
    this.habitanteSeleccionado = habitante;
    lblHabitanteSeleccionado.setText(
        String.format("Seleccionado: %s (ID: %d)", 
            habitante.getNombreCompleto(), 
            habitante.getId())
    );
    
    // El checkbox de descuento NO se marca automáticamente
    // El usuario debe marcarlo manualmente si aplica el descuento
    // Esto mantiene la consistencia con el código Swing original
    
    // Resetear el checkbox al seleccionar un nuevo habitante
    chkDescuento.setSelected(false);
    
    actualizarVista();
}
    
    /**
     * Actualiza toda la vista con los datos del habitante seleccionado
     */
    private void actualizarVista() {
        if (habitanteSeleccionado == null) {
            resumenArea.setText("Seleccione un habitante para ver su resumen");
            bimestresData.clear();
            btnRegistrar.setDisable(true);
            btnPagarTodo.setDisable(true);
            return;
        }
        
        System.out.println("\n🔄 ACTUALIZANDO VISTA - Habitante ID: " + habitanteSeleccionado.getId());
        
        // Obtener estado y cooperaciones por bimestre
        estadoActual = controller.obtenerEstadoObligaciones(habitanteSeleccionado.getId());
        cooperacionesPorBimestre = controller.obtenerCooperacionesPorBimestre(habitanteSeleccionado.getId());
        
        if (estadoActual == null) {
            System.err.println("❌ EstadoActual es NULL");
            return;
        }
        
        estadoActual.setTieneDescuento(chkDescuento.isSelected());
        
        // Actualizar resumen
        resumenArea.setText(estadoActual.getResumenCooperaciones());
        
        // Actualizar tabla por bimestres
        actualizarTablaBimestres();
        
        // Habilitar/deshabilitar botones
        btnRegistrar.setDisable(!estadoActual.aplicanObligaciones());
        btnPagarTodo.setDisable(!estadoActual.tieneCooperacionesPendientes());
        
        // Actualizar cálculos
        actualizarCalculos();
    }
    
    /**
     * Actualiza la tabla de bimestres con los datos actuales
     */
    private void actualizarTablaBimestres() {
        bimestresData.clear();
        
        if (!estadoActual.aplicanObligaciones()) {
            return;
        }
        
        Calendar hoy = Calendar.getInstance();
        int anioActual = hoy.get(Calendar.YEAR);
        int mesActual = hoy.get(Calendar.MONTH) + 1;
        int bimestreActualHoy = (mesActual <= 6) ? 1 : 2;
        
        int mesInicio = estadoActual.getMesInicioObligaciones();
        int bimestreInicio = (mesInicio <= 6) ? 1 : 2;
        
        System.out.println("📅 Año inicio: " + estadoActual.getAnioInicioObligaciones() + 
                          ", Bimestre inicio: " + bimestreInicio);
        System.out.println("📅 Año actual: " + anioActual + 
                          ", Bimestre actual: " + bimestreActualHoy);
        
        // Iterar por cada año y bimestre
        int anio = estadoActual.getAnioInicioObligaciones();
        int bimestre = bimestreInicio;
        int filas = 0;
        
        while (anio < anioActual || (anio == anioActual && bimestre <= bimestreActualHoy)) {
            String clave = anio + "-B" + bimestre;
            CooperacionesPorBimestre coopBim = cooperacionesPorBimestre.getOrDefault(
                clave, new CooperacionesPorBimestre(anio, bimestre)
            );
            
            String castillo = coopBim.getCastillo() + "/1";
            String musica = coopBim.getMusica() + "/1";
            String paseo = coopBim.getPaseo() + "/1";
            
            int pendientesBim = (1 - coopBim.getCastillo())
                              + (1 - coopBim.getMusica())
                              + (1 - coopBim.getPaseo());
            
            String estadoStr = pendientesBim == 0 ? "✓ Completo" : pendientesBim + " pend.";
            String nombreBimestre = (bimestre == 1) ? "Ene-Jun" : "Jul-Dic";
            
            bimestresData.add(new BimestreRow(
                anio, nombreBimestre, castillo, musica, paseo, estadoStr
            ));
            
            System.out.println("   ➕ Fila " + (++filas) + ": " + clave + 
                              " - C:" + castillo + " M:" + musica + " P:" + paseo);
            
            // Avanzar al siguiente bimestre
            if (bimestre == 1) {
                bimestre = 2;
            } else {
                bimestre = 1;
                anio++;
            }
        }
        
        System.out.println("✅ Total filas agregadas: " + filas);
        System.out.println("🎨 Vista actualizada\n");
    }
    
    /**
     * Actualiza los cálculos de monto y la información de pago
     */
    @FXML
    private void actualizarCalculos() {
        if (estadoActual == null) {
            return;
        }
        
        String tipo = cmbTipo.getValue();
        int cantidad = spnCantidad.getValue();
        boolean conDescuento = chkDescuento.isSelected();
        
        // Calcular monto unitario
        double montoUnitario = 0;
        if ("Castillo".equals(tipo) || "Música".equals(tipo)) {
            montoUnitario = conDescuento ? 200.0 : 400.0;
        } else if ("Paseo".equals(tipo)) {
            montoUnitario = conDescuento ? 125.0 : 250.0;
        }
        
        lblMontoUnitario.setText(String.format("$%.2f", montoUnitario));
        lblMontoTotal.setText(String.format("$%.2f", montoUnitario * cantidad));
        
        // Calcular y mostrar qué bimestres se pagarán
        boolean esOtros = "Otros".equals(tipo);
        
        if (!esOtros && cooperacionesPorBimestre != null) {
            StringBuilder info = new StringBuilder();
            info.append("Se pagarán ").append(cantidad).append(" ").append(tipo).append(":\n");
            
            Calendar hoy = Calendar.getInstance();
            int anioActual = hoy.get(Calendar.YEAR);
            int mesActual = hoy.get(Calendar.MONTH) + 1;
            int bimestreActualHoy = (mesActual <= 6) ? 1 : 2;
            
            int mesInicio = estadoActual.getMesInicioObligaciones();
            int bimestreInicio = (mesInicio <= 6) ? 1 : 2;
            
            // Buscar bimestres pendientes
            int porPagar = cantidad;
            int anio = estadoActual.getAnioInicioObligaciones();
            int bimestre = bimestreInicio;
            
            while ((anio < anioActual || (anio == anioActual && bimestre <= bimestreActualHoy))
                    && porPagar > 0) {
                
                String clave = anio + "-B" + bimestre;
                CooperacionesPorBimestre coopBim = cooperacionesPorBimestre.getOrDefault(
                    clave, new CooperacionesPorBimestre(anio, bimestre)
                );
                
                int pendiente = 0;
                if ("Castillo".equals(tipo)) {
                    pendiente = 1 - coopBim.getCastillo();
                } else if ("Música".equals(tipo)) {
                    pendiente = 1 - coopBim.getMusica();
                } else if ("Paseo".equals(tipo)) {
                    pendiente = 1 - coopBim.getPaseo();
                }
                
                if (pendiente > 0) {
                    String nombreBim = (bimestre == 1) ? "Ene-Jun" : "Jul-Dic";
                    info.append("• ").append(anio).append(" ").append(nombreBim).append("\n");
                    porPagar--;
                }
                
                // Avanzar al siguiente bimestre
                if (bimestre == 1) {
                    bimestre = 2;
                } else {
                    bimestre = 1;
                    anio++;
                }
            }
            
            if (porPagar > 0) {
                info.append("⚠ Sobran ").append(porPagar).append(" (ya al corriente)");
            }
            
            txtInfoPago.setText(info.toString());
        } else {
            txtInfoPago.setText(esOtros ? "Cooperación sin límite" : "Seleccione tipo y cantidad");
        }
    }
    
    /**
     * Registra el pago de cooperaciones
     */
    @FXML
    private void registrarPago() {
        if (habitanteSeleccionado == null || estadoActual == null) {
            return;
        }
        
        String tipo = cmbTipo.getValue();
        int cantidad = spnCantidad.getValue();
        boolean conDescuento = chkDescuento.isSelected();
        
        // Validación para "Otros"
        if ("Otros".equals(tipo) && txtDescripcion.getText().trim().isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING,
                "Datos Incompletos",
                "La descripción es obligatoria para cooperaciones tipo 'Otros'.");
            return;
        }
        
        // Validación de fecha
        if (dpFechaPago.getValue() == null) {
            mostrarAlerta(Alert.AlertType.WARNING,
                "Datos Incompletos",
                "Seleccione una fecha de pago.");
            return;
        }
        
        // Calcular monto
        double montoUnitario = 0;
        if ("Castillo".equals(tipo) || "Música".equals(tipo)) {
            montoUnitario = conDescuento ? 200.0 : 400.0;
        } else if ("Paseo".equals(tipo)) {
            montoUnitario = conDescuento ? 125.0 : 250.0;
        }
        
        double montoTotal = montoUnitario * cantidad;
        
        // Confirmar registro
        Optional<ButtonType> resultado = mostrarConfirmacion(
            "Confirmar Registro",
            String.format("¿Registrar %d cooperación(es) de %s por $%.2f?", 
                cantidad, tipo, montoTotal)
        );
        
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            // Convertir LocalDate a Date
            Date fechaPago = Date.from(
                dpFechaPago.getValue().atStartOfDay(ZoneId.systemDefault()).toInstant()
            );
            
            // Usar el método de pagos progresivos
            boolean exito = controller.registrarCooperacionesProgresivas(
                habitanteSeleccionado.getId(),
                tipo,
                cantidad,
                conDescuento,
                fechaPago
            );
            
            if (exito) {
                mostrarAlerta(Alert.AlertType.INFORMATION,
                    "Éxito",
                    "Cooperaciones registradas exitosamente.");
                
                // Recargar datos
                try {
                    Thread.sleep(100);
                } catch (InterruptedException ex) {
                    // Ignorar
                }
                
                actualizarVista();
                
                // Resetear formulario
                spnCantidad.getValueFactory().setValue(1);
                txtDescripcion.clear();
            } else {
                mostrarAlerta(Alert.AlertType.ERROR,
                    "Error",
                    "Error al registrar las cooperaciones.");
            }
        }
    }
    
    /**
     * Paga todas las cooperaciones pendientes
     */
    @FXML
    private void pagarTodoPendiente() {
        if (estadoActual == null) {
            return;
        }
        
        estadoActual.setTieneDescuento(chkDescuento.isSelected());
        boolean conDescuento = chkDescuento.isSelected();
        
        String mensaje = String.format(
            "¿Pagar TODAS las cooperaciones pendientes?\n\n"
            + "• Castillo: %d ($%.2f)\n"
            + "• Música: %d ($%.2f)\n"
            + "• Paseo: %d ($%.2f)\n\n"
            + "TOTAL: $%.2f%s",
            estadoActual.getPendientesCastillo(),
            estadoActual.getPendientesCastillo() * (conDescuento ? 200.0 : 400.0),
            estadoActual.getPendientesMusica(),
            estadoActual.getPendientesMusica() * (conDescuento ? 200.0 : 400.0),
            estadoActual.getPendientesPaseo(),
            estadoActual.getPendientesPaseo() * (conDescuento ? 125.0 : 250.0),
            estadoActual.getMontoTotalPendiente(),
            conDescuento ? " (con descuento)" : ""
        );
        
        Optional<ButtonType> resultado = mostrarConfirmacion(
            "Confirmar Pago Total",
            mensaje
        );
        
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            Date hoy = new Date();
            
            // Registrar cada tipo de cooperación pendiente
            boolean exitoCastillo = true;
            boolean exitoMusica = true;
            boolean exitoPaseo = true;
            
            if (estadoActual.getPendientesCastillo() > 0) {
                exitoCastillo = controller.registrarCooperacionesProgresivas(
                    habitanteSeleccionado.getId(),
                    "Castillo",
                    estadoActual.getPendientesCastillo(),
                    conDescuento,
                    hoy
                );
            }
            
            if (estadoActual.getPendientesMusica() > 0) {
                exitoMusica = controller.registrarCooperacionesProgresivas(
                    habitanteSeleccionado.getId(),
                    "Música",
                    estadoActual.getPendientesMusica(),
                    conDescuento,
                    hoy
                );
            }
            
            if (estadoActual.getPendientesPaseo() > 0) {
                exitoPaseo = controller.registrarCooperacionesProgresivas(
                    habitanteSeleccionado.getId(),
                    "Paseo",
                    estadoActual.getPendientesPaseo(),
                    conDescuento,
                    hoy
                );
            }
            
            if (exitoCastillo && exitoMusica && exitoPaseo) {
                mostrarAlerta(Alert.AlertType.INFORMATION,
                    "Éxito",
                    "Todas las cooperaciones han sido pagadas exitosamente.");
            } else {
                mostrarAlerta(Alert.AlertType.WARNING,
                    "Advertencia",
                    "Algunas cooperaciones no pudieron ser registradas.");
            }
            
            // Recargar datos
            try {
                Thread.sleep(100);
            } catch (InterruptedException ex) {
                // Ignorar
            }
            
            actualizarVista();
        }
    }
    
    // ==================== MÉTODOS AUXILIARES ====================
    
    /**
     * Muestra una alerta al usuario
     */
    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
    
    /**
     * Muestra un diálogo de confirmación
     */
    private Optional<ButtonType> mostrarConfirmacion(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        return alert.showAndWait();
    }
    
    // ==================== CLASE INTERNA PARA FILAS DE LA TABLA ====================
    
    /**
     * Clase que representa una fila en la tabla de bimestres
     */
    public static class BimestreRow {
        private final int anio;
        private final String bimestre;
        private final String castillo;
        private final String musica;
        private final String paseo;
        private final String estado;
        
        public BimestreRow(int anio, String bimestre, String castillo, 
                          String musica, String paseo, String estado) {
            this.anio = anio;
            this.bimestre = bimestre;
            this.castillo = castillo;
            this.musica = musica;
            this.paseo = paseo;
            this.estado = estado;
        }
        
        public int getAnio() { return anio; }
        public String getBimestre() { return bimestre; }
        public String getCastillo() { return castillo; }
        public String getMusica() { return musica; }
        public String getPaseo() { return paseo; }
        public String getEstado() { return estado; }
    }
}