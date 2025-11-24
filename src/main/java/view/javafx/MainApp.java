package view.javafx;

import javafx.application.Application;
import javafx.event.EventHandler;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import controller.SessionManager;
import threads.SessionMonitorThread;

/**
 * Clase principal de la aplicación JavaFX
 * SIAP Tianguistenco - Sistema Integral de Administración Poblacional
 */
public class MainApp extends Application {
    
    private static Stage primaryStage;
    private static Scene loginScene;
    private static Scene mainScene;
    private static Thread sessionMonitorThread;
    
    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;
        
        // Configurar propiedades de la ventana
        primaryStage.setTitle("Consejo de Participación Ciudadana");
        primaryStage.setMinHeight(800);
        primaryStage.setMinWidth(1280);
        primaryStage.setMaximized(true);
        
        // Cargar icono de la aplicación
        try {
            primaryStage.getIcons().add(new Image(getClass().getResourceAsStream("/images/icon.png")));
        } catch (Exception e) {
            System.out.println("⚠ No se pudo cargar el icono de la aplicación");
        }
        
        // Iniciar hilo monitor de sesión
        startSessionMonitor();
        
        // Mostrar pantalla de login
        showLoginScreen();
        
        primaryStage.show();
        
        // Configurar cierre de sesión al cerrar ventana
        primaryStage.setOnCloseRequest(event -> {
            stopSessionMonitor();
            SessionManager.logout();
            System.exit(0);
        });
    }
    
    /**
     * Inicia el hilo monitor de sesión
     */
    private static void startSessionMonitor() {
        if (sessionMonitorThread == null || !sessionMonitorThread.isAlive()) {
            SessionMonitorThread monitor = new SessionMonitorThread();
            sessionMonitorThread = new Thread(monitor, "SessionMonitor");
            sessionMonitorThread.setDaemon(true);
            sessionMonitorThread.start();
            System.out.println("✓ Monitor de sesión iniciado");
        }
    }
    
    /**
     * Detiene el hilo monitor de sesión
     */
    private static void stopSessionMonitor() {
        if (sessionMonitorThread != null && sessionMonitorThread.isAlive()) {
            sessionMonitorThread.interrupt();
            System.out.println("✓ Monitor de sesión detenido");
        }
    }
    
    /**
     * Muestra la pantalla de login
     */
    public static void showLoginScreen() {
        try {
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/fxml/LoginView.fxml"));
            loginScene = new Scene(loader.load());
            loginScene.getStylesheets().add(MainApp.class.getResource("/css/styles.css").toExternalForm());
            primaryStage.setScene(loginScene);
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("✗ Error al cargar LoginView: " + e.getMessage());
        }
    }
    
    /**
     * Muestra la pantalla principal después del login
     */
    public static void showMainScreen() {
        try {
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/fxml/MainView.fxml"));
            mainScene = new Scene(loader.load());
            mainScene.getStylesheets().add(MainApp.class.getResource("/css/styles.css").toExternalForm());
            
            // Agregar listeners para detectar actividad del usuario
            addActivityListeners(mainScene);
            
            primaryStage.setScene(mainScene);
            System.out.println("✓ Pantalla principal cargada");
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("✗ Error al cargar MainView: " + e.getMessage());
        }
    }
    
    /**
     * Agrega listeners para detectar actividad del usuario
     */
    private static void addActivityListeners(Scene scene) {
        // Detector de actividad con mouse
        EventHandler<MouseEvent> mouseActivityHandler = event -> {
            if (SessionManager.isUserLoggedIn()) {
                SessionManager.updateActivity();
            }
        };
        
        // Detector de actividad con teclado
        EventHandler<KeyEvent> keyActivityHandler = event -> {
            if (SessionManager.isUserLoggedIn()) {
                SessionManager.updateActivity();
            }
        };
        
        // Agregar listeners a la escena
        scene.addEventFilter(MouseEvent.MOUSE_MOVED, mouseActivityHandler);
        scene.addEventFilter(MouseEvent.MOUSE_CLICKED, mouseActivityHandler);
        scene.addEventFilter(MouseEvent.MOUSE_DRAGGED, mouseActivityHandler);
        scene.addEventFilter(KeyEvent.KEY_PRESSED, keyActivityHandler);
        
        System.out.println("✓ Listeners de actividad configurados");
    }
    
    /**
     * Obtiene el Stage principal
     */
    public static Stage getPrimaryStage() {
        return primaryStage;
    }
    
    @Override
    public void stop() throws Exception {
        stopSessionMonitor();
        super.stop();
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}