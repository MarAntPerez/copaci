package threads;

import java.util.concurrent.TimeUnit;

/**
 * Hilo que ejecuta tareas de registro automático periódicas.
 * En este caso, verifica habitualmente (cada 24 horas) habitantes que hayan cumplido mayoría de edad.
 */
public class RegistroAutomaticoThread implements Runnable {

    // Intervalo de tiempo entre verificaciones (24 horas en milisegundos)
    private static final long CHECK_INTERVAL = TimeUnit.HOURS.toMillis(24);

    /**
     * Método que ejecuta el ciclo infinito del hilo.
     * Cada 24 horas imprime un mensaje simulando la verificación de habitantes que cumplen mayoría de edad.
     * El hilo se puede interrumpir para detenerlo limpiamente.
     */
    @Override
    public void run() {
        System.out.println("Hilo de registro automático iniciado. Verificando cada 24 horas.");
        while (!Thread.currentThread().isInterrupted()) {
            try {
                // Simula la tarea principal que se deberá implementar, por ejemplo consultas o registros
                System.out.println("[Registro Automático] Verificando habitantes que cumplieron mayoría de edad...");

                // Espera el intervalo definido (24 horas) antes de la próxima verificación
                Thread.sleep(CHECK_INTERVAL);
            } catch (InterruptedException e) {
                // Al recibir una interrupción durante sleep, se marca nuevamente el hilo como interrumpido
                Thread.currentThread().interrupt();
                System.out.println("Hilo de registro automático interrumpido.");
            }
        }
    }
}
