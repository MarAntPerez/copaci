package view.javafx.controllers;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import controller.AppController;
import controller.CooperacionesPorBimestre;
import model.*;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.font.PdfFont;

import java.awt.Desktop;
import java.io.File;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.*;

public class ConsultaViewController implements Initializable {
    
    // Búsqueda de habitante
    @FXML private TextField searchField;
    @FXML private Button btnBuscar;
    @FXML private Button btnConsultar;
    @FXML private Button btnGenerarPDF;
    @FXML private TableView<Habitante> tablaHabitantes;
    @FXML private TableColumn<Habitante, Integer> colId;
    @FXML private TableColumn<Habitante, String> colNombre;
    @FXML private TableColumn<Habitante, String> colCurp;
    @FXML private TableColumn<Habitante, Integer> colEdad;
    
    // Datos personales
    @FXML private GridPane datosPersonalesGrid;
    
    // Cooperaciones
    @FXML private TextArea resumenCooperaciones;
    @FXML private TableView<CooperacionRow> tablaCooperaciones;
    @FXML private TableColumn<CooperacionRow, Integer> colCoopAnio;
    @FXML private TableColumn<CooperacionRow, Integer> colCoopBimestre;
    @FXML private TableColumn<CooperacionRow, String> colCoopCastillo;
    @FXML private TableColumn<CooperacionRow, String> colCoopMusica;
    @FXML private TableColumn<CooperacionRow, String> colCoopPaseo;
    @FXML private TableColumn<CooperacionRow, String> colCoopEstado;
    
    // Faenas
    @FXML private TextArea resumenFaenas;
    @FXML private TableView<FaenaRow> tablaFaenas;
    @FXML private TableColumn<FaenaRow, Integer> colFaenaAnio;
    @FXML private TableColumn<FaenaRow, String> colFaenaMes;
    @FXML private TableColumn<FaenaRow, String> colFaenaNombre;
    @FXML private TableColumn<FaenaRow, String> colFaenaDescripcion;
    @FXML private TableColumn<FaenaRow, String> colFaenaFecha;
    @FXML private TableColumn<FaenaRow, String> colFaenaHoras;
    @FXML private TableColumn<FaenaRow, String> colFaenaCuota;
    @FXML private TableColumn<FaenaRow, String> colFaenaEstado;
    
    // Donaciones
    @FXML private TextArea resumenDonaciones;
    @FXML private TableView<DonacionRow> tablaDonaciones;
    @FXML private TableColumn<DonacionRow, Integer> colDonacionId;
    @FXML private TableColumn<DonacionRow, String> colDonacionFecha;
    @FXML private TableColumn<DonacionRow, String> colDonacionDescripcion;
    @FXML private TableColumn<DonacionRow, String> colDonacionMonto;
    
    private final AppController controller = new AppController();
    private final ObservableList<Habitante> habitantesData = FXCollections.observableArrayList();
    private final ObservableList<CooperacionRow> cooperacionesData = FXCollections.observableArrayList();
    private final ObservableList<FaenaRow> faenasData = FXCollections.observableArrayList();
    private final ObservableList<DonacionRow> donacionesData = FXCollections.observableArrayList();
    
    private Habitante habitanteSeleccionado;
    private ExpedienteCompleto expedienteActual;
    
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        configurarTablaHabitantes();
        configurarTablaCooperaciones();
        configurarTablaFaenas();
        configurarTablaDonaciones();
        
        limpiarExpediente();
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
                habitanteSeleccionado = newSelection;
                btnConsultar.setDisable(newSelection == null);
            }
        );
        
        searchField.setOnAction(e -> buscarHabitantes());
    }
    
    private void configurarTablaCooperaciones() {
        colCoopAnio.setCellValueFactory(new PropertyValueFactory<>("anio"));
        colCoopBimestre.setCellValueFactory(new PropertyValueFactory<>("bimestre"));
        colCoopCastillo.setCellValueFactory(new PropertyValueFactory<>("castillo"));
        colCoopMusica.setCellValueFactory(new PropertyValueFactory<>("musica"));
        colCoopPaseo.setCellValueFactory(new PropertyValueFactory<>("paseo"));
        colCoopEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        
        tablaCooperaciones.setItems(cooperacionesData);
    }
    
    private void configurarTablaFaenas() {
        colFaenaAnio.setCellValueFactory(new PropertyValueFactory<>("anio"));
        colFaenaMes.setCellValueFactory(new PropertyValueFactory<>("mes"));
        colFaenaNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colFaenaDescripcion.setCellValueFactory(new PropertyValueFactory<>("descripcion"));
        colFaenaFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        colFaenaHoras.setCellValueFactory(new PropertyValueFactory<>("horas"));
        colFaenaCuota.setCellValueFactory(new PropertyValueFactory<>("cuota"));
        colFaenaEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        
        tablaFaenas.setItems(faenasData);
    }
    
    private void configurarTablaDonaciones() {
        colDonacionId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colDonacionFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        colDonacionDescripcion.setCellValueFactory(new PropertyValueFactory<>("descripcion"));
        colDonacionMonto.setCellValueFactory(new PropertyValueFactory<>("monto"));
        
        tablaDonaciones.setItems(donacionesData);
    }
    
    @FXML
    private void buscarHabitantes() {
        String termino = searchField.getText().trim();
        habitantesData.clear();
        List<Habitante> resultados = controller.buscarHabitantes(termino);
        habitantesData.addAll(resultados);
    }
    
    @FXML
    private void consultarExpediente() {
        System.out.println("\n=== INICIO CONSULTA EXPEDIENTE ===");
        
        if (habitanteSeleccionado == null) {
            System.out.println("ERROR: No hay habitante seleccionado");
            mostrarAlerta(Alert.AlertType.WARNING, "Selección Requerida", 
                "Debe seleccionar un habitante de la tabla");
            return;
        }
        
        System.out.println("Habitante seleccionado: " + habitanteSeleccionado.getNombreCompleto());
        System.out.println("ID: " + habitanteSeleccionado.getId());
        
        try {
            System.out.println("Llamando a controller.consultarExpedienteCompleto...");
            ExpedienteCompleto expediente = controller.consultarExpedienteCompleto(habitanteSeleccionado.getId());
            
            System.out.println("Expediente obtenido: " + (expediente != null ? "OK" : "NULL"));
            
            if (expediente == null) {
                System.out.println("ERROR: El controller retornó null");
                mostrarAlerta(Alert.AlertType.ERROR, "Error", 
                    "No se pudo obtener el expediente del habitante");
                return;
            }
            
            System.out.println("Verificando contenido del expediente...");
            System.out.println("  - Habitante en expediente: " + (expediente.getHabitante() != null ? "OK" : "NULL"));
            System.out.println("  - Expediente en expediente: " + (expediente.getExpediente() != null ? "OK" : "NULL"));
            
            if (expediente.getHabitante() == null) {
                System.out.println("ERROR: El expediente no contiene datos del habitante");
                mostrarAlerta(Alert.AlertType.ERROR, "Error", 
                    "El expediente está incompleto (sin datos del habitante)");
                return;
            }
            
            // ⚠️ CRÍTICO: Guardar el expediente ANTES de cualquier otra operación
            System.out.println("Asignando expediente a this.expedienteActual...");
            this.expedienteActual = expediente;
            System.out.println("Verificación: this.expedienteActual es null? " + (this.expedienteActual == null));
            
            if (this.expedienteActual != null) {
                System.out.println("✓ expedienteActual asignado correctamente");
                System.out.println("  Nombre en expedienteActual: " + this.expedienteActual.getHabitante().getNombreCompleto());
            } else {
                System.out.println("✗ ERROR: expedienteActual sigue siendo null después de asignar");
            }
            
            // Mostrar el expediente en la interfaz
            System.out.println("Mostrando expediente en la interfaz...");
            mostrarExpediente(expediente);
            
            // Habilitar el botón PDF
            System.out.println("Habilitando botón PDF...");
            btnGenerarPDF.setDisable(false);
            
            System.out.println("✓ Expediente cargado y mostrado correctamente");
            
        } catch (NullPointerException npe) {
            System.err.println("ERROR: NullPointerException en consultarExpediente");
            npe.printStackTrace();
            mostrarAlerta(Alert.AlertType.ERROR, "Error", 
                "Error al consultar el expediente: dato nulo inesperado\n\n" + npe.getMessage());
        } catch (Exception e) {
            System.err.println("ERROR: Excepción en consultarExpediente");
            e.printStackTrace();
            mostrarAlerta(Alert.AlertType.ERROR, "Error", 
                "Error al consultar el expediente: " + e.getMessage());
        }
        
        System.out.println("=== FIN CONSULTA EXPEDIENTE ===\n");
    }
    
    @FXML
    private void generarYAbrirPDF() {
        System.out.println("\n=== INICIO GENERACIÓN PDF ===");
        System.out.println("Estado actual:");
        System.out.println("  - expedienteActual es null? " + (expedienteActual == null));
        System.out.println("  - habitanteSeleccionado es null? " + (habitanteSeleccionado == null));
        
        // ⚠️ VALIDACIÓN CRÍTICA
        if (habitanteSeleccionado == null) {
            System.out.println("ERROR: No hay habitante seleccionado");
            mostrarAlerta(Alert.AlertType.WARNING, "Selección Requerida", 
                "Debe seleccionar un habitante antes de generar el PDF");
            return;
        }
        
        if (expedienteActual == null) {
            System.out.println("ADVERTENCIA: expedienteActual es null, intentando recargar...");
            // Intentar cargar el expediente automáticamente
            try {
                ExpedienteCompleto expediente = controller.consultarExpedienteCompleto(habitanteSeleccionado.getId());
                if (expediente != null && expediente.getHabitante() != null) {
                    this.expedienteActual = expediente;
                    System.out.println("✓ Expediente recargado exitosamente");
                } else {
                    System.out.println("ERROR: No se pudo recargar el expediente");
                    mostrarAlerta(Alert.AlertType.ERROR, "Error", 
                        "No se pudo cargar el expediente.\nPor favor, use el botón 'Consultar Expediente' primero.");
                    return;
                }
            } catch (Exception e) {
                System.err.println("ERROR al recargar expediente: " + e.getMessage());
                e.printStackTrace();
                mostrarAlerta(Alert.AlertType.ERROR, "Error", 
                    "Error al cargar el expediente: " + e.getMessage());
                return;
            }
        }
        
        // Verificación final
        if (expedienteActual == null || expedienteActual.getHabitante() == null) {
            System.out.println("ERROR CRÍTICO: expedienteActual o habitante siguen siendo null");
            mostrarAlerta(Alert.AlertType.ERROR, "Error", 
                "No se puede generar el PDF sin datos del expediente.\nPor favor, consulte el expediente primero.");
            return;
        }
        
        System.out.println("✓ Validaciones pasadas, procediendo a generar PDF...");
        
        try {
            System.out.println("Generando nombre de archivo...");
            
            // Crear nombre de archivo con el nombre del habitante
            String nombreCompleto = habitanteSeleccionado.getNombreCompleto();
            if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
                nombreCompleto = "Expediente";
            }
            
            // Sanitizar el nombre del archivo
            String nombreArchivo = "Expediente_" + 
                nombreCompleto.replaceAll("[^a-zA-Z0-9]", "_") + 
                "_" + System.currentTimeMillis() + ".pdf";
            
            System.out.println("Nombre de archivo: " + nombreArchivo);
            
            File pdfFile = new File(System.getProperty("user.home"), nombreArchivo);
            System.out.println("Ruta completa: " + pdfFile.getAbsolutePath());
            
            // Generar el PDF
            System.out.println("Llamando a generarPDF...");
            generarPDF(pdfFile);
            System.out.println("✓ PDF generado exitosamente");
            
            // Abrir el PDF
            if (Desktop.isDesktopSupported()) {
                System.out.println("Desktop soportado, abriendo PDF...");
                Desktop.getDesktop().open(pdfFile);
                System.out.println("✓ PDF abierto");
            } else {
                System.out.println("Desktop NO soportado en este sistema");
            }
            
            mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", 
                "PDF generado exitosamente en:\n" + pdfFile.getAbsolutePath());
            
        } catch (Exception e) {
            System.err.println("ERROR al generar PDF: " + e.getMessage());
            e.printStackTrace();
            mostrarAlerta(Alert.AlertType.ERROR, "Error", 
                "Error al generar el PDF:\n" + e.getMessage() + 
                "\n\nRevisa la consola para más detalles.");
        }
        
        System.out.println("=== FIN GENERACIÓN PDF ===\n");
    }
    
    private void generarPDF(File file) throws Exception {
        System.out.println("  Iniciando generación de documento PDF...");
        
        // Verificación de seguridad adicional
        if (expedienteActual == null) {
            throw new IllegalStateException("expedienteActual es null en generarPDF");
        }
        if (expedienteActual.getHabitante() == null) {
            throw new IllegalStateException("expedienteActual.getHabitante() es null en generarPDF");
        }
        
        PdfWriter writer = new PdfWriter(file);
        PdfDocument pdfDoc = new PdfDocument(writer);
        Document document = new Document(pdfDoc);
        
        System.out.println("  Configurando fuentes...");
        // Definir fuentes
        PdfFont fontBold = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
        PdfFont fontNormal = PdfFontFactory.createFont(StandardFonts.HELVETICA);
        
        // Color verde para títulos
        DeviceRgb colorVerde = new DeviceRgb(0, 100, 0);
        
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        Habitante h = expedienteActual.getHabitante();
        Expediente e = expedienteActual.getExpediente();
        
        System.out.println("  Agregando título...");
        // Título principal
        Paragraph titulo = new Paragraph("EXPEDIENTE PERSONAL")
            .setFont(fontBold)
            .setFontSize(18)
            .setFontColor(colorVerde)
            .setTextAlignment(TextAlignment.CENTER)
            .setMarginBottom(20);
        document.add(titulo);
        
        System.out.println("  Agregando datos personales...");
        // Datos personales
        document.add(new Paragraph("DATOS PERSONALES")
            .setFont(fontBold)
            .setFontSize(14)
            .setFontColor(colorVerde)
            .setMarginTop(10)
            .setMarginBottom(10));
        
        // Tabla de datos personales (2 columnas)
        Table tablaDatos = new Table(UnitValue.createPercentArray(new float[]{1, 3}))
            .useAllAvailableWidth();
        
        addCellToTable(tablaDatos, "Expediente:", fontBold, colorVerde);
        addCellToTable(tablaDatos, e != null ? String.valueOf(e.getId()) : "N/A", fontNormal, null);
        
        addCellToTable(tablaDatos, "Fecha de alta:", fontBold, colorVerde);
        addCellToTable(tablaDatos, e != null && e.getFechaAlta() != null ? sdf.format(e.getFechaAlta()) : "N/A", fontNormal, null);
        
        addCellToTable(tablaDatos, "Estado del expediente:", fontBold, colorVerde);
        addCellToTable(tablaDatos, e != null ? e.getEstado() : "N/A", fontNormal, null);
        
        addCellToTable(tablaDatos, "Nombre completo:", fontBold, colorVerde);
        addCellToTable(tablaDatos, h.getNombreCompleto() != null ? h.getNombreCompleto() : "N/A", fontNormal, null);
        
        addCellToTable(tablaDatos, "CURP:", fontBold, colorVerde);
        addCellToTable(tablaDatos, h.getCurp() != null ? h.getCurp() : "N/A", fontNormal, null);
        
        addCellToTable(tablaDatos, "Fecha de nacimiento:", fontBold, colorVerde);
        addCellToTable(tablaDatos, h.getFechaNacimiento() != null ? sdf.format(h.getFechaNacimiento()) : "N/A", fontNormal, null);
        
        addCellToTable(tablaDatos, "Lugar de nacimiento:", fontBold, colorVerde);
        addCellToTable(tablaDatos, h.getLugarNacimiento() != null ? h.getLugarNacimiento() : "N/A", fontNormal, null);
        
        addCellToTable(tablaDatos, "Sexo:", fontBold, colorVerde);
        addCellToTable(tablaDatos, h.getSexo() != null ? (h.getSexo().equals("H") ? "Hombre" : "Mujer") : "N/A", fontNormal, null);
        
        addCellToTable(tablaDatos, "Dirección:", fontBold, colorVerde);
        addCellToTable(tablaDatos, h.getDireccion() != null ? h.getDireccion() : "N/A", fontNormal, null);
        
        addCellToTable(tablaDatos, "División:", fontBold, colorVerde);
        addCellToTable(tablaDatos, h.getDivision() != null ? h.getDivision() : "N/A", fontNormal, null);
        
        addCellToTable(tablaDatos, "Manzana:", fontBold, colorVerde);
        addCellToTable(tablaDatos, h.getManzana() != null ? h.getManzana() : "N/A", fontNormal, null);
        
        addCellToTable(tablaDatos, "Teléfono:", fontBold, colorVerde);
        addCellToTable(tablaDatos, h.getTelefono() != null ? h.getTelefono() : "N/A", fontNormal, null);
        
        addCellToTable(tablaDatos, "Originario de Amalaya:", fontBold, colorVerde);
        addCellToTable(tablaDatos, h.getOriginario() ? "Sí" : "No", fontNormal, null);
        
        addCellToTable(tablaDatos, "Estado Civil:", fontBold, colorVerde);
        addCellToTable(tablaDatos, h.getEstadoCivil() != null ? h.getEstadoCivil() : "N/A", fontNormal, null);
        
        addCellToTable(tablaDatos, "Grado de estudios:", fontBold, colorVerde);
        addCellToTable(tablaDatos, h.getGradoEstudios() != null ? h.getGradoEstudios() : "N/A", fontNormal, null);
        
        addCellToTable(tablaDatos, "Certificado de comunero No.:", fontBold, colorVerde);
        addCellToTable(tablaDatos, h.getCeritificadoComuneroNo() != null ? h.getCeritificadoComuneroNo() : "N/A", fontNormal, null);
        
        document.add(tablaDatos);
        
        System.out.println("  Agregando cooperaciones...");
        // Cooperaciones
        document.add(new Paragraph("\nCOOPERACIONES")
            .setFont(fontBold)
            .setFontSize(14)
            .setFontColor(colorVerde)
            .setMarginTop(20)
            .setMarginBottom(10));
        
        if (resumenCooperaciones != null && !resumenCooperaciones.getText().isEmpty()) {
            document.add(new Paragraph(resumenCooperaciones.getText())
                .setFont(fontNormal)
                .setFontSize(10)
                .setMarginBottom(10));
        }
        
        if (!cooperacionesData.isEmpty()) {
            Table tablaCoops = new Table(UnitValue.createPercentArray(new float[]{1, 1, 1, 1, 1, 2}))
                .useAllAvailableWidth();
            
            // Encabezados
            addHeaderCell(tablaCoops, "Año", fontBold, colorVerde);
            addHeaderCell(tablaCoops, "Bimestre", fontBold, colorVerde);
            addHeaderCell(tablaCoops, "Castillo", fontBold, colorVerde);
            addHeaderCell(tablaCoops, "Música", fontBold, colorVerde);
            addHeaderCell(tablaCoops, "Paseo", fontBold, colorVerde);
            addHeaderCell(tablaCoops, "Estado", fontBold, colorVerde);
            
            // Datos
            for (CooperacionRow row : cooperacionesData) {
                tablaCoops.addCell(new Cell().add(new Paragraph(row.getAnio().toString()).setFont(fontNormal).setFontSize(9)));
                tablaCoops.addCell(new Cell().add(new Paragraph(row.getBimestre().toString()).setFont(fontNormal).setFontSize(9)));
                tablaCoops.addCell(new Cell().add(new Paragraph(row.getCastillo()).setFont(fontNormal).setFontSize(9)));
                tablaCoops.addCell(new Cell().add(new Paragraph(row.getMusica()).setFont(fontNormal).setFontSize(9)));
                tablaCoops.addCell(new Cell().add(new Paragraph(row.getPaseo()).setFont(fontNormal).setFontSize(9)));
                tablaCoops.addCell(new Cell().add(new Paragraph(row.getEstado()).setFont(fontNormal).setFontSize(9)));
            }
            
            document.add(tablaCoops);
        }
        
        System.out.println("  Agregando faenas...");
        // Faenas
        document.add(new Paragraph("\nFAENAS")
            .setFont(fontBold)
            .setFontSize(14)
            .setFontColor(colorVerde)
            .setMarginTop(20)
            .setMarginBottom(10));
        
        if (resumenFaenas != null && !resumenFaenas.getText().isEmpty()) {
            document.add(new Paragraph(resumenFaenas.getText())
                .setFont(fontNormal)
                .setFontSize(10)
                .setMarginBottom(10));
        }
        
        if (!faenasData.isEmpty()) {
            Table tablaFaen = new Table(UnitValue.createPercentArray(new float[]{1, 1.5f, 2, 3, 1.5f, 1, 1, 1.5f}))
                .useAllAvailableWidth();
            
            // Encabezados
            addHeaderCell(tablaFaen, "Año", fontBold, colorVerde);
            addHeaderCell(tablaFaen, "Mes", fontBold, colorVerde);
            addHeaderCell(tablaFaen, "Nombre", fontBold, colorVerde);
            addHeaderCell(tablaFaen, "Descripción", fontBold, colorVerde);
            addHeaderCell(tablaFaen, "Fecha", fontBold, colorVerde);
            addHeaderCell(tablaFaen, "Horas", fontBold, colorVerde);
            addHeaderCell(tablaFaen, "Cuota", fontBold, colorVerde);
            addHeaderCell(tablaFaen, "Estado", fontBold, colorVerde);
            
            // Datos
            for (FaenaRow row : faenasData) {
                tablaFaen.addCell(new Cell().add(new Paragraph(row.getAnio().toString()).setFont(fontNormal).setFontSize(8)));
                tablaFaen.addCell(new Cell().add(new Paragraph(row.getMes()).setFont(fontNormal).setFontSize(8)));
                tablaFaen.addCell(new Cell().add(new Paragraph(row.getNombre()).setFont(fontNormal).setFontSize(8)));
                tablaFaen.addCell(new Cell().add(new Paragraph(row.getDescripcion()).setFont(fontNormal).setFontSize(8)));
                tablaFaen.addCell(new Cell().add(new Paragraph(row.getFecha()).setFont(fontNormal).setFontSize(8)));
                tablaFaen.addCell(new Cell().add(new Paragraph(row.getHoras()).setFont(fontNormal).setFontSize(8)));
                tablaFaen.addCell(new Cell().add(new Paragraph(row.getCuota()).setFont(fontNormal).setFontSize(8)));
                tablaFaen.addCell(new Cell().add(new Paragraph(row.getEstado()).setFont(fontNormal).setFontSize(8)));
            }
            
            document.add(tablaFaen);
        }
        
        System.out.println("  Agregando donaciones...");
        // Donaciones
        document.add(new Paragraph("\nDONACIONES")
            .setFont(fontBold)
            .setFontSize(14)
            .setFontColor(colorVerde)
            .setMarginTop(20)
            .setMarginBottom(10));
        
        if (resumenDonaciones != null && !resumenDonaciones.getText().isEmpty()) {
            document.add(new Paragraph(resumenDonaciones.getText())
                .setFont(fontNormal)
                .setFontSize(10)
                .setMarginBottom(10));
        }
        
        if (!donacionesData.isEmpty()) {
            Table tablaDons = new Table(UnitValue.createPercentArray(new float[]{1, 2, 5, 2}))
                .useAllAvailableWidth();
            
            // Encabezados
            addHeaderCell(tablaDons, "ID", fontBold, colorVerde);
            addHeaderCell(tablaDons, "Fecha", fontBold, colorVerde);
            addHeaderCell(tablaDons, "Descripción", fontBold, colorVerde);
            addHeaderCell(tablaDons, "Monto", fontBold, colorVerde);
            
            // Datos
            for (DonacionRow row : donacionesData) {
                tablaDons.addCell(new Cell().add(new Paragraph(row.getId().toString()).setFont(fontNormal).setFontSize(9)));
                tablaDons.addCell(new Cell().add(new Paragraph(row.getFecha()).setFont(fontNormal).setFontSize(9)));
                tablaDons.addCell(new Cell().add(new Paragraph(row.getDescripcion()).setFont(fontNormal).setFontSize(9)));
                tablaDons.addCell(new Cell().add(new Paragraph(row.getMonto()).setFont(fontNormal).setFontSize(9)));
            }
            
            document.add(tablaDons);
        }
        
        System.out.println("  Agregando pie de página...");
        // Pie de página con fecha de generación
        document.add(new Paragraph("\n\nDocumento generado el: " + new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date()))
            .setFont(fontNormal)
            .setFontSize(8)
            .setTextAlignment(TextAlignment.CENTER)
            .setMarginTop(20));
        
        System.out.println("  Cerrando documento...");
        document.close();
        System.out.println("  ✓ Documento PDF completado");
    }
    
    private void addCellToTable(Table table, String content, PdfFont font, DeviceRgb color) {
        Paragraph p = new Paragraph(content).setFont(font).setFontSize(10);
        if (color != null) {
            p.setFontColor(color);
        }
        table.addCell(new Cell().add(p).setBorder(null).setPadding(3));
    }
    
    private void addHeaderCell(Table table, String content, PdfFont font, DeviceRgb color) {
        table.addHeaderCell(new Cell()
            .add(new Paragraph(content).setFont(font).setFontSize(9).setFontColor(ColorConstants.WHITE))
            .setBackgroundColor(color)
            .setTextAlignment(TextAlignment.CENTER)
            .setPadding(5));
    }
    
    private void mostrarExpediente(ExpedienteCompleto exp) {
        System.out.println("  Mostrando expediente en interfaz...");
        limpiarExpediente();
        
        cargarDatosPersonales(exp);
        cargarCooperaciones(exp);
        cargarFaenas(exp);
        cargarDonaciones(exp);
        
        System.out.println("  ✓ Expediente mostrado");
    }
    
    private void cargarDatosPersonales(ExpedienteCompleto exp) {
        datosPersonalesGrid.getChildren().clear();
        
        Habitante h = exp.getHabitante();
        Expediente e = exp.getExpediente();
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        
        int row = 0;
        
        // Título
        Label titulo = new Label("EXPEDIENTE PERSONAL");
        titulo.setFont(Font.font("System", FontWeight.BOLD, 16));
        titulo.setStyle("-fx-text-fill: #006400;");
        GridPane.setColumnSpan(titulo, 4);
        GridPane.setMargin(titulo, new Insets(0, 0, 10, 0));
        datosPersonalesGrid.add(titulo, 0, row++, 4, 1);
        
        // Fila 1
        addDataRow(datosPersonalesGrid, row++, "Expediente:", e != null ? String.valueOf(e.getId()) : "N/A",
                   "Fecha de alta:", e != null && e.getFechaAlta() != null ? sdf.format(e.getFechaAlta()) : "N/A");
        
        // Fila 2
        addDataRow(datosPersonalesGrid, row++, "Estado del expediente:", e != null ? e.getEstado() : "N/A",
                   "Sexo:", h.getSexo() != null ? (h.getSexo().equals("H") ? "Hombre" : "Mujer") : "N/A");
        
        // Fila 3 - Nombre completo
        Label lblNombre = createBoldLabel("Nombre:");
        Label valNombre = createValueLabel(h.getNombreCompleto());
        GridPane.setColumnSpan(valNombre, 3);
        datosPersonalesGrid.add(lblNombre, 0, row);
        datosPersonalesGrid.add(valNombre, 1, row++);
        
        // Fila 4
        addDataRow(datosPersonalesGrid, row++, "Fecha de nacimiento:", 
                   h.getFechaNacimiento() != null ? sdf.format(h.getFechaNacimiento()) : "N/A",
                   "Lugar de nacimiento:", h.getLugarNacimiento() != null ? h.getLugarNacimiento() : "N/A");
        
        // Fila 5 - CURP
        Label lblCurp = createBoldLabel("CURP:");
        Label valCurp = createValueLabel(h.getCurp() != null ? h.getCurp() : "N/A");
        GridPane.setColumnSpan(valCurp, 3);
        datosPersonalesGrid.add(lblCurp, 0, row);
        datosPersonalesGrid.add(valCurp, 1, row++);
        
        // Fila 6 - Dirección
        Label lblDireccion = createBoldLabel("Dirección:");
        Label valDireccion = createValueLabel(h.getDireccion() != null ? h.getDireccion() : "N/A");
        GridPane.setColumnSpan(valDireccion, 3);
        datosPersonalesGrid.add(lblDireccion, 0, row);
        datosPersonalesGrid.add(valDireccion, 1, row++);
        
        // Fila 7
        addDataRow(datosPersonalesGrid, row++, "División:", h.getDivision() != null ? h.getDivision() : "N/A",
                   "Manzana:", h.getManzana() != null ? h.getManzana() : "N/A");
        
        // Fila 8
        Boolean originario = h.getOriginario();
        String originarioTexto = (originario ? "Sí" : "No");
        addDataRow(datosPersonalesGrid, row++, "Teléfono:", h.getTelefono() != null ? h.getTelefono() : "N/A",
                   "Originario de Amalaya:", originarioTexto);
        
        // Fila 9
        addDataRow(datosPersonalesGrid, row++, "Estado Civil:", h.getEstadoCivil() != null ? h.getEstadoCivil() : "N/A",
                   "Grado de estudios:", h.getGradoEstudios() != null ? h.getGradoEstudios() : "N/A");
        
        // Fila 10 - Certificado
        Label lblCertificado = createBoldLabel("Certificado de comunero No.:");
        Label valCertificado = createValueLabel(h.getCeritificadoComuneroNo() != null ? h.getCeritificadoComuneroNo() : "N/A");
        GridPane.setColumnSpan(valCertificado, 3);
        datosPersonalesGrid.add(lblCertificado, 0, row);
        datosPersonalesGrid.add(valCertificado, 1, row++);
    }
    
    private void addDataRow(GridPane grid, int row, String label1, String value1, String label2, String value2) {
        grid.add(createBoldLabel(label1), 0, row);
        grid.add(createValueLabel(value1), 1, row);
        grid.add(createBoldLabel(label2), 2, row);
        grid.add(createValueLabel(value2), 3, row);
    }
    
    private Label createBoldLabel(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("System", FontWeight.BOLD, 12));
        label.setStyle("-fx-text-fill: #006400;");
        return label;
    }
    
    private Label createValueLabel(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("System", 12));
        return label;
    }
    
    private void cargarCooperaciones(ExpedienteCompleto exp) {
        cooperacionesData.clear();
        
        // Obtener estado de obligaciones
        EstadoObligaciones estado = controller.obtenerEstadoObligaciones(habitanteSeleccionado.getId());
        if (estado != null) {
            resumenCooperaciones.setText(estado.getResumenCooperaciones());
            
            Map<String, CooperacionesPorBimestre> cooperaciones = controller.obtenerCooperacionesPorBimestre(habitanteSeleccionado.getId());
            
            if (estado.aplicanObligaciones() && cooperaciones != null) {
                Calendar hoy = Calendar.getInstance();
                int anioActual = hoy.get(Calendar.YEAR);
                int mesActual = hoy.get(Calendar.MONTH) + 1;
                int bimestreActualHoy = (mesActual <= 6) ? 1 : 2;
                
                int mesInicio = estado.getMesInicioObligaciones();
                int bimestreInicio = (mesInicio <= 6) ? 1 : 2;
                
                int anio = estado.getAnioInicioObligaciones();
                int bimestre = bimestreInicio;
                
                while (anio < anioActual || (anio == anioActual && bimestre <= bimestreActualHoy)) {
                    String clave = anio + "-B" + bimestre;
                    CooperacionesPorBimestre coopBim = cooperaciones.getOrDefault(
                        clave, new CooperacionesPorBimestre(anio, bimestre)
                    );
                    
                    cooperacionesData.add(new CooperacionRow(
                        anio,
                        bimestre,
                        coopBim.getCastillo() + "/1",
                        coopBim.getMusica() + "/1",
                        coopBim.getPaseo() + "/1",
                        (coopBim.getCastillo() + coopBim.getMusica() + coopBim.getPaseo() >= 3) ? "✓ Completo" : "Pendiente"
                    ));
                    
                    bimestre++;
                    if (bimestre > 2) {
                        bimestre = 1;
                        anio++;
                    }
                }
            }
        } else {
            resumenCooperaciones.setText("No hay información de cooperaciones disponible");
        }
    }
    
    private void cargarFaenas(ExpedienteCompleto exp) {
        faenasData.clear();
        
        EstadoObligaciones estado = controller.obtenerEstadoObligaciones(habitanteSeleccionado.getId());
        if (estado != null) {
            resumenFaenas.setText(estado.getResumenFaenas());
            
            List<Faena> faenas = exp.getFaenas();
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            
            if (faenas != null) {
                // Agrupar faenas por año/mes para mostrar en la tabla
                Map<String, FaenaRow> faenasPorMes = new HashMap<>();
                
                for (Faena f : faenas) {
                    if (f.getFecha() != null) {
                        Calendar cal = Calendar.getInstance();
                        cal.setTime(f.getFecha());
                        int anio = cal.get(Calendar.YEAR);
                        int mes = cal.get(Calendar.MONTH) + 1;
                        String clave = anio + "-" + mes;
                        
                        String nombreMes = obtenerNombreMes(mes);
                        String horas = f.getHoras() > 0 ? String.valueOf(f.getHoras()) : "-";
                        String cuota = f.getCuota() > 0 ? "$" + f.getCuota() : "-";
                        
                        faenasPorMes.put(clave, new FaenaRow(
                            anio,
                            nombreMes,
                            f.getNombre(),
                            f.getDescripcion(),
                            sdf.format(f.getFecha()),
                            horas,
                            cuota,
                            "✓ Completa"
                        ));
                    }
                }
                
                faenasData.addAll(faenasPorMes.values());
            }
        } else {
            resumenFaenas.setText("No hay información de faenas disponible");
        }
    }
    
    private String obtenerNombreMes(int mes) {
        String[] meses = {"", "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
                         "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"};
        return meses[mes];
    }
    
    private void cargarDonaciones(ExpedienteCompleto exp) {
        donacionesData.clear();
        
        List<Donacion> donaciones = exp.getDonaciones();
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        
        if (donaciones != null && !donaciones.isEmpty()) {
            java.math.BigDecimal total = java.math.BigDecimal.ZERO;
            
            for (Donacion d : donaciones) {
                donacionesData.add(new DonacionRow(
                    d.getId(),
                    sdf.format(d.getFechaDonacion()),
                    d.getDescripcion(),
                    "$" + String.format("%.2f", d.getMonto())
                ));
                total = total.add(d.getMonto());
            }
            
            StringBuilder resumen = new StringBuilder();
            resumen.append("Total de donaciones: ").append(donaciones.size()).append("\n");
            resumen.append("Monto total donado: $").append(String.format("%.2f", total));
            resumenDonaciones.setText(resumen.toString());
        } else {
            resumenDonaciones.setText("No hay donaciones registradas");
        }
    }
    
    private void limpiarExpediente() {
        datosPersonalesGrid.getChildren().clear();
        cooperacionesData.clear();
        faenasData.clear();
        donacionesData.clear();
        resumenCooperaciones.clear();
        resumenFaenas.clear();
        resumenDonaciones.clear();
        expedienteActual = null;
        btnGenerarPDF.setDisable(true);
    }
    
    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
    
    // Clases internas para las filas de las tablas
    public static class CooperacionRow {
        private final Integer anio;
        private final Integer bimestre;
        private final String castillo;
        private final String musica;
        private final String paseo;
        private final String estado;
        
        public CooperacionRow(Integer anio, Integer bimestre, String castillo, 
                             String musica, String paseo, String estado) {
            this.anio = anio;
            this.bimestre = bimestre;
            this.castillo = castillo;
            this.musica = musica;
            this.paseo = paseo;
            this.estado = estado;
        }
        
        public Integer getAnio() { return anio; }
        public Integer getBimestre() { return bimestre; }
        public String getCastillo() { return castillo; }
        public String getMusica() { return musica; }
        public String getPaseo() { return paseo; }
        public String getEstado() { return estado; }
    }
    
    public static class FaenaRow {
        private final Integer anio;
        private final String mes;
        private final String nombre;
        private final String descripcion;
        private final String fecha;
        private final String horas;
        private final String cuota;
        private final String estado;
        
        public FaenaRow(Integer anio, String mes, String nombre, String descripcion,
                       String fecha, String horas, String cuota, String estado) {
            this.anio = anio;
            this.mes = mes;
            this.nombre = nombre;
            this.descripcion = descripcion;
            this.fecha = fecha;
            this.horas = horas;
            this.cuota = cuota;
            this.estado = estado;
        }
        
        public Integer getAnio() { return anio; }
        public String getMes() { return mes; }
        public String getNombre() { return nombre; }
        public String getDescripcion() { return descripcion; }
        public String getFecha() { return fecha; }
        public String getHoras() { return horas; }
        public String getCuota() { return cuota; }
        public String getEstado() { return estado; }
    }
    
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