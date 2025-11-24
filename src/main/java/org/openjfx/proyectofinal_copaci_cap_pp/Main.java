/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package org.openjfx.proyectofinal_copaci_cap_pp;

import util.PasswordUtil;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("--- Generador de Hashes de Contraseña para SIAP ---");
        System.out.print("Introduce la nueva contraseña que deseas hashear: ");

        String password = scanner.nextLine();

        if (password != null && !password.trim().isEmpty()) {
            // Llama al mismo método que usaría la aplicación
            String hashedPassword = PasswordUtil.hashPassword(password);

            System.out.println("\n¡Hash generado con éxito!");
            System.out.println("Contraseña en texto plano: " + password);
            System.out.println("Hash BCrypt (copia y pega esto en tu SQL):");
            System.out.println(hashedPassword);
        } else {
            System.out.println("No se introdujo ninguna contraseña.");
        }

        scanner.close();
    }
}