/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package threads;

import controller.AppController;
import model.Cooperacion;
import model.Faena;
import model.Habitante;
import javax.swing.*;
import java.util.function.Consumer;


public class PersistenciaThread implements Runnable {

    private final Object dataToSave;
    private final AppController controller;
    private final Consumer<Boolean> onCompleteCallback; // Callback para notificar el resultado a la UI


    public PersistenciaThread(Object data, AppController controller, Consumer<Boolean> onCompleteCallback) {
        this.dataToSave = data;
        this.controller = controller;
        this.onCompleteCallback = onCompleteCallback;
    }

    @Override
    public void run() {
        System.out.println("Starting persistence task in background for: " + dataToSave.getClass().getSimpleName());
        boolean success = false;


        if (dataToSave instanceof Habitante) {
            success = controller.registrarHabitante((Habitante) dataToSave);
        } else if (dataToSave instanceof Cooperacion) {

            success = controller.registrarCooperacion((Cooperacion) dataToSave);
        } else if (dataToSave instanceof Faena) {

            success = controller.registrarFaena((Faena) dataToSave);
        }

        System.out.println("Persistence task finished with result: " + (success ? "SUCCESS" : "FAILURE"));
        final boolean result = success;


        javax.swing.SwingUtilities.invokeLater(() -> onCompleteCallback.accept(result));
    }
}
