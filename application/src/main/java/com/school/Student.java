package com.school;

import java.sql.*;
import java.util.Scanner;

public class Student {

    public static void menu(Scanner sc) {
        while (true) {
            System.out.println("\n--- STUDENT MENU ---");
            System.out.println("1. Add  2. View  3. Update  4. Delete  0. Back");
            System.out.print("Choice: ");
            switch (sc.nextLine().trim()) {
                case "1" -> add(sc);
                case "2" -> view();
                case "3" -> update(sc);
                case "4" -> delete(sc);
                case "0" -> { return; }
                default -> System.out.println("Invalid.");
            }
        }
    }

    private static void add(Scanner sc) {
        System.out.print("Name: ");   String name  = sc.nextLine().trim();
        System.out.print("Age: ");    int    age   = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Class: ");  String cls   = sc.nextLine().trim();
        System.out.print("Email: ");  String email = sc.nextLine().trim();
        System.out.print("Phone: ");  String phone = sc.nextLine().trim();

        String sql = "INSERT INTO students (name,age,class_name,email,phone) VALUES (?,?,?,?,?)";
        try (Connection c = Database.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, name); ps.setInt(2, age); ps.setString(3, cls);
            ps.setString(4, email); ps.setString(5, phone);
            ps.executeUpdate();
            System.out.println("✅ Student added.");
        } catch (SQLException e) { System.out.println("❌ " + e.getMessage()); }
    }

    private static void view() {
        try (Connection c = Database.connect();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM students")) {
            System.out.println("\nID | NAME | AGE | CLASS | EMAIL | PHONE");
            System.out.println("-------------------------------------------");
            while (rs.next())
                System.out.printf("%d | %s | %d | %s | %s | %s%n",
                    rs.getInt("id"), rs.getString("name"), rs.getInt("age"),
                    rs.getString("class_name"), rs.getString("email"), rs.getString("phone"));
        } catch (SQLException e) { System.out.println("❌ " + e.getMessage()); }
    }

    private static void update(Scanner sc) {
        System.out.print("Student ID: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        System.out.print("New name (blank = keep): ");  String name = sc.nextLine().trim();
        System.out.print("New class (blank = keep): "); String cls  = sc.nextLine().trim();

        if (name.isEmpty() && cls.isEmpty()) { System.out.println("⚠️ Nothing to update."); return; }

        StringBuilder sql = new StringBuilder("UPDATE students SET ");
        java.util.List<Object> vals = new java.util.ArrayList<>();
        if (!name.isEmpty()) { sql.append("name=?, ");       vals.add(name); }
        if (!cls.isEmpty())  { sql.append("class_name=?, "); vals.add(cls); }
        sql.setLength(sql.length() - 2);
        sql.append(" WHERE id=?");
        vals.add(id);

        try (Connection c = Database.connect(); PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < vals.size(); i++) ps.setObject(i + 1, vals.get(i));
            System.out.println(ps.executeUpdate() > 0 ? "✅ Updated." : "❌ No such ID.");
        } catch (SQLException e) { System.out.println("❌ " + e.getMessage()); }
    }

    private static void delete(Scanner sc) {
        System.out.print("Student ID: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement("DELETE FROM students WHERE id=?")) {
            ps.setInt(1, id);
            System.out.println(ps.executeUpdate() > 0 ? "✅ Deleted." : "❌ No such ID.");
        } catch (SQLException e) { System.out.println("❌ " + e.getMessage()); }
    }
}
