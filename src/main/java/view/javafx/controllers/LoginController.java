package view.javafx.controllers;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import controller.AppController;
import controller.SessionManager;
import view.javafx.MainApp;

import java.net.URL;
import java.util.ResourceBundle;

public class LoginController implements Initializable {
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private TextField showPasswordField;
    @FXML private CheckBox togglePassword;
    @FXML private Button loginButton;
    @FXML private Label errorLabel;

    private final AppController controller = new AppController();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        errorLabel.setVisible(false);
        showPasswordField.setVisible(false);

        // Sincronizar campos de contraseña
        passwordField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!togglePassword.isSelected()) {
                showPasswordField.setText(newVal);
            }
        });
        showPasswordField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (togglePassword.isSelected()) {
                passwordField.setText(newVal);
            }
        });

        togglePassword.setOnAction(e -> {
            if (togglePassword.isSelected()) {
                showPasswordField.setText(passwordField.getText());
                showPasswordField.setVisible(true);
                passwordField.setVisible(false);
            } else {
                passwordField.setText(showPasswordField.getText());
                passwordField.setVisible(true);
                showPasswordField.setVisible(false);
            }
        });

        passwordField.setOnKeyPressed(this::handleKeyPress);
        showPasswordField.setOnKeyPressed(this::handleKeyPress);
        usernameField.setOnKeyPressed(this::handleKeyPress);
    }

    private void handleKeyPress(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            handleLogin();
        }
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password;

        // Obtener la contraseña del campo que está visible
        if (passwordField.isVisible()) {
            password = passwordField.getText();
        } else {
            password = showPasswordField.getText();
        }

        if (username.isEmpty() || password.isEmpty()) {
            showError("Por favor, ingrese usuario y contraseña");
            return;
        }

        loginButton.setDisable(true);
        errorLabel.setVisible(false);
        
        System.out.println(username);
        System.out.println(password);

        if (controller.validarUsuario(username, password.toCharArray())) {
            SessionManager.login(username);
            usernameField.clear();
            passwordField.clear();
            showPasswordField.clear();
            MainApp.showMainScreen();
        } else {
            showError("Usuario o contraseña incorrectos");
            loginButton.setDisable(false);
            passwordField.clear();
            showPasswordField.clear();
            if (passwordField.isVisible()) {
                passwordField.requestFocus();
            } else {
                showPasswordField.requestFocus();
            }
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        shakeNode(errorLabel);
    }

    private void shakeNode(javafx.scene.Node node) {
        javafx.animation.TranslateTransition shake = new javafx.animation.TranslateTransition(
            javafx.util.Duration.millis(100), node
        );
        shake.setFromX(0);
        shake.setToX(10);
        shake.setCycleCount(4);
        shake.setAutoReverse(true);
        shake.play();
    }
}
