package com.school;

import java.sql.*;
import java.util.Scanner;

public class Teacher {

    public static void menu(Scanner sc) {
        while (true) {
            System.out.println("\n--- TEACHER MENU ---");
            System.out.println("1. Add  2. View  3. Delete  0. Back");
            System.out.print("Choice: ");
            switch (sc.nextLine().trim()) {
                case "1" -> add(sc);
                case "2" -> view();
                case "3" -> delete(sc);
                case "0" -> { return; }
                default -> System.out.println("Invalid.");
            }
        }
    }

    private static void add(Scanner sc) {
        System.out.print("Name: ");    String name    = sc.nextLine().trim();
        System.out.print("Subject: "); String subject = sc.nextLine().trim();
        System.out.print("Email: ");   String email   = sc.nextLine().trim();
        System.out.print("Phone: ");   String phone   = sc.nextLine().trim();

        String sql = "INSERT INTO teachers (name,subject,email,phone) VALUES (?,?,?,?)";
        try (Connection c = Database.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, name); ps.setString(2, subject);
            ps.setString(3, email); ps.setString(4, phone);
            ps.executeUpdate();
            System.out.println("✅ Teacher added.");
        } catch (SQLException e) { System.out.println("❌ " + e.getMessage()); }
    }

    private static void view() {
        try (Connection c = Database.connect();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM teachers")) {
            System.out.println("\nID | NAME | SUBJECT | EMAIL | PHONE");
            System.out.println("-------------------------------------");
            while (rs.next())
                System.out.printf("%d | %s | %s | %s | %s%n",
                    rs.getInt("id"), rs.getString("name"), rs.getString("subject"),
                    rs.getString("email"), rs.getString("phone"));
        } catch (SQLException e) { System.out.println("❌ " + e.getMessage()); }
    }

    private static void delete(Scanner sc) {
        System.out.print("Teacher ID: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement("DELETE FROM teachers WHERE id=?")) {
            ps.setInt(1, id);
            System.out.println(ps.executeUpdate() > 0 ? "✅ Deleted." : "❌ No such ID.");
        } catch (SQLException e) { System.out.println("❌ " + e.getMessage()); }
    }
}
