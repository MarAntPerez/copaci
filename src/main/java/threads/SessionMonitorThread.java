package threads;

import controller.SessionManager;
import javafx.application.Platform;
import view.javafx.MainApp;
import java.util.concurrent.TimeUnit;

/**
 * Hilo monitor de sesión para JavaFX
 * Detecta inactividad y cierra sesión automáticamente
 */
public class SessionMonitorThread implements Runnable {
    
    private static final long INACTIVITY_TIMEOUT_MS = TimeUnit.MINUTES.toMillis(15);
    private volatile boolean running = true;
    
    /**
     * Constructor
     */
    public SessionMonitorThread() {
        // No necesitamos pasar MainFrame, usamos MainApp directamente
    }
    
    @Override
    public void run() {
        System.out.println("🔒 Hilo monitor de sesión iniciado. Timeout: 15 minutos.");
        
        while (running && !Thread.currentThread().isInterrupted()) {
            try {
                // Solo monitorear si hay un usuario logueado
                if (SessionManager.isUserLoggedIn()) {
                    long lastActivity = SessionManager.getLastActivityTime();
                    long currentTime = System.currentTimeMillis();
                    long inactiveTime = currentTime - lastActivity;
                    
                    // Verificar si se excedió el tiempo de inactividad
                    if (inactiveTime > INACTIVITY_TIMEOUT_MS) {
                        System.out.println("⚠️ Inactividad detectada por " + 
                            TimeUnit.MILLISECONDS.toMinutes(inactiveTime) + 
                            " minutos. Cerrando sesión...");
                        
                        // Ejecutar el logout en el hilo de JavaFX
                        Platform.runLater(() -> forceLogout());
                        
                        // Esperar un poco después del logout para evitar múltiples llamadas
                        Thread.sleep(TimeUnit.SECONDS.toMillis(5));
                    }
                }
                
                // Verificar cada 30 segundos
                Thread.sleep(TimeUnit.SECONDS.toMillis(30));
                
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("🛑 Hilo monitor de sesión interrumpido.");
                break;
            } catch (Exception e) {
                System.err.println("❌ Error en monitor de sesión: " + e.getMessage());
                e.printStackTrace();
            }
        }
        
        System.out.println("✅ Hilo monitor de sesión finalizado.");
    }
    
    /**
     * Fuerza el cierre de sesión por inactividad
     */
    private void forceLogout() {
        try {
            // Mostrar alerta al usuario
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.WARNING
            );
            alert.setTitle("Sesión Cerrada");
            alert.setHeaderText("Sesión cerrada por inactividad");
            alert.setContentText("Su sesión ha sido cerrada debido a 15 minutos de inactividad.\n" +
                                "Por favor, inicie sesión nuevamente.");
            
            // Cerrar sesión
            SessionManager.logout();
            
            // Mostrar la alerta
            alert.showAndWait();
            
            // Volver a la pantalla de login
            MainApp.showLoginScreen();
            
        } catch (Exception e) {
            System.err.println("Error al forzar logout: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Detiene el monitor de sesión
     */
    public void stop() {
        running = false;
        System.out.println("🛑 Deteniendo monitor de sesión...");
    }
}