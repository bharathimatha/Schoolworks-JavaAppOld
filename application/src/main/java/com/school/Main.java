package com.school;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Database.waitForDb();     // Docker-safe: waits for MySQL
        Database.setup();         // creates tables if missing

        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n╔════════════════════════════╗");
            System.out.println("║   SCHOOL MANAGEMENT SYSTEM ║");
            System.out.println("╚════════════════════════════╝");
            System.out.println("1. Login   2. Register   0. Exit");
            System.out.print("Choice: ");
            switch (sc.nextLine().trim()) {
                case "1" -> {
                    String[] u = Auth.loginScreen(sc);
                    if (u != null) dashboard(sc, u[0], u[1]);
                }
                case "2" -> Auth.registerScreen(sc);
                case "0" -> { System.out.println("Bye!"); return; }
                default -> System.out.println("Invalid.");
            }
        }
    }

    private static void dashboard(Scanner sc, String user, String role) {
        while (true) {
            System.out.println("\n===== DASHBOARD (" + user + " | " + role + ") =====");
            System.out.println("1. Students   2. Teachers   0. Logout");
            System.out.print("Choice: ");
            switch (sc.nextLine().trim()) {
                case "1" -> Student.menu(sc);
                case "2" -> Teacher.menu(sc);
                case "0" -> { System.out.println("👋 Logged out."); return; }
                default -> System.out.println("Invalid.");
            }
        }
    }
}
