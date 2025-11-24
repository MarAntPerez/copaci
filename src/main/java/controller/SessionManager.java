package controller;

import java.util.concurrent.TimeUnit;

/**
 * Gestor de sesión de usuario
 * Compatible con JavaFX
 */
public class SessionManager {
    
    private static String currentUser = null;
    private static long lastActivityTime = 0;
    private static boolean isLoggedIn = false;
    
    /**
     * Inicia sesión para un usuario
     */
    public static void login(String username) {
        currentUser = username;
        isLoggedIn = true;
        updateActivity();
        System.out.println("Sesión iniciada para: " + username);
    }
    
    /**
     * Cierra la sesión actual
     */
    public static void logout() {
        System.out.println("Sesión cerrada para: " + currentUser);
        currentUser = null;
        isLoggedIn = false;
        lastActivityTime = 0;
    }
    
    /**
     * Actualiza el tiempo de última actividad
     */
    public static void updateActivity() {
        lastActivityTime = System.currentTimeMillis();
    }
    
    /**
     * Obtiene el usuario actual
     */
    public static String getCurrentUser() {
        return currentUser;
    }
    
    /**
     * Verifica si hay un usuario logueado
     */
    public static boolean isUserLoggedIn() {
        return isLoggedIn;
    }
    
    /**
     * Obtiene el tiempo de última actividad
     */
    public static long getLastActivityTime() {
        return lastActivityTime;
    }
    
    /**
     * Obtiene el tiempo de inactividad en milisegundos
     */
    public static long getInactivityTime() {
        if (!isLoggedIn) {
            return 0;
        }
        return System.currentTimeMillis() - lastActivityTime;
    }
    
    /**
     * Verifica si la sesión ha expirado por inactividad
     * @param timeoutMinutes Tiempo de inactividad permitido en minutos
     * @return true si la sesión ha expirado
     */
    public static boolean hasSessionExpired(int timeoutMinutes) {
        if (!isLoggedIn) {
            return false;
        }
        long timeoutMs = TimeUnit.MINUTES.toMillis(timeoutMinutes);
        return getInactivityTime() > timeoutMs;
    }
    
    /**
     * Obtiene información de la sesión para debug
     */
    public static String getSessionInfo() {
        if (!isLoggedIn) {
            return "Sin sesión activa";
        }
        long inactivitySeconds = TimeUnit.MILLISECONDS.toSeconds(getInactivityTime());
        return String.format("Usuario: %s | Inactividad: %d segundos", 
                           currentUser, inactivitySeconds);
    }
}