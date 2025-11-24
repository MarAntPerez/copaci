package main;

import controller.DatabaseManager;
import threads.RegistroAutomaticoThread;
import view.javafx.MainApp;

/**
 * Punto de entrada principal de la aplicación JavaFX.
 * Configura la conexión a la base de datos e inicia la aplicación JavaFX.
 * 
 * NOTA: El SessionMonitorThread ahora se inicia desde MainApp
 * porque necesita acceso a la ventana JavaFX, no Swing.
 */
public class Main {
    
    public static void main(String[] args) {
        // Establecer conexión con la base de datos antes de iniciar la UI
        System.out.println("Conectando a la base de datos...");
        DatabaseManager.connect();
        
        // Iniciar hilo de registro automático
        startRegistroAutomaticoThread();
        
        // Registrar hook para cerrar la conexión al terminar la aplicación
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Cerrando conexión a la base de datos...");
            DatabaseManager.disconnect();
        }));
        
        // Lanzar la aplicación JavaFX
        System.out.println("Iniciando aplicación JavaFX...");
        MainApp.launch(MainApp.class, args);
    }
    
    /**
     * Inicia el hilo daemon de registro automático.
     */
    private static void startRegistroAutomaticoThread() {
        Thread registroAutomatico = new Thread(new RegistroAutomaticoThread());
        registroAutomatico.setName("RegistroAutomaticoThread");
        registroAutomatico.setDaemon(true);
        registroAutomatico.start();
        System.out.println("Hilo de registro automático iniciado");
    }
}