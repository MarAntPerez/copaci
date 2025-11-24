package view.javafx.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Pane;
import javafx.scene.control.Button;
import javafx.animation.TranslateTransition;
import javafx.util.Duration;
import controller.SessionManager;
import view.javafx.MainApp;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controlador principal con sidebar y área de contenido dinámica
 */
public class MainViewController implements Initializable {

    @FXML
    private VBox sidebar;

    @FXML
    private Label usernameLabel;

    @FXML
    private Label titleLabel;

    @FXML
    private StackPane contentArea;

    @FXML
    private Button btnHabitantes;

    @FXML
    private Button btnCooperaciones;

    @FXML
    private Button btnFaenas;

    @FXML
    private Button btnDonaciones;

    @FXML
    private Button btnConsulta;

    @FXML
    private Button btnCerrarSesion;

    private Button activeButton = null;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Configurar nombre de usuario
        String username = SessionManager.getCurrentUser();
        if (username != null) {
            usernameLabel.setText("Usuario: " + username);
        }

        // Cargar vista de habitantes por defecto
        loadHabitantesView();
        setActiveButton(btnHabitantes);
    }

    /**
     * Carga la vista de gestión de habitantes
     */
    @FXML
    private void loadHabitantesView() {
        loadView("/fxml/HabitantesView.fxml", "Gestión de Habitantes");
        setActiveButton(btnHabitantes);
    }

    /**
     * Carga la vista de cooperaciones
     */
    @FXML
    private void loadCooperacionesView() {
        loadView("/fxml/CooperacionesView.fxml", "Registro de Cooperaciones");
        setActiveButton(btnCooperaciones);
    }

    /**
     * Carga la vista de faenas
     */
    @FXML
    private void loadFaenasView() {
        loadView("/fxml/FaenasView.fxml", "Registro de Faenas");
        setActiveButton(btnFaenas);
    }

    /**
     * Carga la vista de donaciones
     */
    @FXML
    private void loadDonacionesView() {
        loadView("/fxml/DonacionesView.fxml", "Registro de Donaciones");
        setActiveButton(btnDonaciones);
    }

    /**
     * Carga la vista de consulta de expedientes
     */
    @FXML
    private void loadConsultaView() {
        loadView("/fxml/ConsultaView.fxml", "Consulta de Expedientes");
        setActiveButton(btnConsulta);
    }

    /**
     * Cierra la sesión y vuelve al login
     */
    @FXML
    private void cerrarSesion() {
        SessionManager.logout();
        MainApp.showLoginScreen();
    }

    /**
     * Método genérico para cargar vistas en el área de contenido
     */
    private void loadView(String fxmlPath, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));

            // Cargar como Pane genérico en lugar de AnchorPane específico
            Pane view = loader.load();

            // Animación de transición
            TranslateTransition transition = new TranslateTransition(Duration.millis(300), view);
            transition.setFromX(50);
            transition.setToX(0);
            view.setOpacity(0);

            contentArea.getChildren().clear();
            contentArea.getChildren().add(view);

            // Fade in
            javafx.animation.FadeTransition fadeIn = new javafx.animation.FadeTransition(Duration.millis(300), view);
            fadeIn.setFromValue(0);
            fadeIn.setToValue(1);

            fadeIn.play();
            transition.play();

            // Actualizar título
            titleLabel.setText(title);

        } catch (java.io.IOException e) {
            // Si el archivo FXML no existe, mostrar mensaje en el área de contenido
            e.printStackTrace();
            System.err.println("Error al cargar la vista: " + fxmlPath);
            showPlaceholder(title);
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error al cargar la vista: " + fxmlPath);
            showPlaceholder(title);
        }
    }

    /**
     * Muestra un placeholder cuando la vista no está disponible
     */
    private void showPlaceholder(String title) {
        VBox placeholder = new VBox(20);
        placeholder.setAlignment(javafx.geometry.Pos.CENTER);
        placeholder.setStyle("-fx-background-color: white; -fx-padding: 50px;");

        Label messageLabel = new Label("Vista: " + title);
        messageLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #757575;");

        Label statusLabel = new Label("En desarrollo...");
        statusLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #BDBDBD;");

        placeholder.getChildren().addAll(messageLabel, statusLabel);

        contentArea.getChildren().clear();
        contentArea.getChildren().add(placeholder);

        titleLabel.setText(title);
    }

    /**
     * Marca un botón como activo visualmente
     */
    private void setActiveButton(Button button) {
        // Remover clase active de todos los botones
        if (activeButton != null) {
            activeButton.getStyleClass().remove("active");
        }

        // Agregar clase active al botón seleccionado
        if (!button.getStyleClass().contains("active")) {
            button.getStyleClass().add("active");
        }

        activeButton = button;
    }
}
