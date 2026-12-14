package com.school;

import java.util.Scanner;

public class Auth {

    public static String[] loginScreen(Scanner sc) {
        System.out.println("\n===== LOGIN =====");
        System.out.print("Username: ");
        String u = sc.nextLine().trim();
        System.out.print("Password: ");
        String p = sc.nextLine().trim();

        String[] result = Database.login(u, p);
        if (result != null) {
            System.out.println("✅ Welcome, " + result[0] + " (" + result[1] + ")");
            return result;
        }
        System.out.println("❌ Invalid credentials.");
        return null;
    }

    public static void registerScreen(Scanner sc) {
        System.out.println("\n===== REGISTER =====");
        System.out.print("Username: ");
        String u = sc.nextLine().trim();
        System.out.print("Password: ");
        String p = sc.nextLine().trim();
        System.out.print("Role (admin/teacher): ");
        String r = sc.nextLine().trim().toLowerCase();

        if (!r.equals("admin") && !r.equals("teacher")) {
            System.out.println("❌ Role must be admin or teacher.");
            return;
        }
        if (Database.register(u, p, r)) System.out.println("✅ Registered.");
    }
}}
