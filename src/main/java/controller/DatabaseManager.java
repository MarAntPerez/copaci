package controller;

import javax.swing.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Gestiona la conexión con la base de datos usando el patrón Singleton.
 * Asegura que solo exista una única instancia de conexión activa durante la ejecución de la aplicación.
 */
public class DatabaseManager {

    // Parámetros de configuración para la conexión a la base de datos
    private static final String DB_HOST = "localhost";
    private static final String DB_PORT = "3306";
    private static final String DB_NAME = "copaci";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "1234"; // Contraseña para acceso a BD

    // URL de conexión JDBC construida dinámicamente con los parámetros anteriores
    private static final String URL = "jdbc:mysql://" + DB_HOST + ":" + DB_PORT + "/" + DB_NAME + "?useSSL=false&serverTimezone=UTC";

    // Variable estática que contendrá la conexión activa (única instancia)
    private static Connection connection = null;

    // Constructor privado para evitar instanciación externa y asegurar patrón Singleton
    private DatabaseManager() {}

    /**
     * Método sincronizado para establecer conexión a la base de datos,
     * solo crea una conexión si no existe o si está cerrada.
     * Muestra mensajes en consola y alerta gráfica si falla la conexión,
     * terminando la aplicación en caso de error crítico.
     */
    public static synchronized void connect() {
        try {
            if (connection == null || connection.isClosed()) {
                System.out.println("Attempting to connect to database...");
                connection = DriverManager.getConnection(URL, DB_USER, DB_PASSWORD);
                System.out.println("Database connection established successfully.");
            }
        } catch (SQLException e) {
            System.err.println("FATAL ERROR: Could not connect to the database.");
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,
                    "No se pudo conectar a la base de datos.\n" +
                    "Por favor, verifique que el servidor de base de datos esté activo y la configuración sea correcta.\n\n" +
                    "Error: " + e.getMessage(),
                    "Error de Conexión Crítico",
                    JOptionPane.ERROR_MESSAGE);
            System.exit(1); // Termina la aplicación si no se puede conectar
        }
    }

    /**
     * Provee la conexión activa a la base de datos.
     * Si no existe conexión o está cerrada, intenta reconectar automáticamente.
     *
     * @return Objeto Connection activo
     */
    public static synchronized Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                System.out.println("Connection was closed or null. Reconnecting...");
                connect();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return connection;
    }

    /**
     * Método sincronizado para cerrar la conexión con la base de datos.
     * Solo cierra la conexión si está abierta para evitar errores.
     */
    public static synchronized void disconnect() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("Error while closing the database connection: " + e.getMessage());
        }
    }
}
