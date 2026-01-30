package de.unibremen.cs.swp.bokerfi;

import org.junit.jupiter.api.Test;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class DbResetTest {

    @Test
    public void resetDatabase() {
        String url = "jdbc:mariadb://localhost:3306/";
        String user = "bokerfi";
        String pass = "bokerfi";

        try (Connection conn = DriverManager.getConnection(url, user, pass);
                Statement stmt = conn.createStatement()) {

            System.out.println("Dropping database bokerfi...");
            stmt.executeUpdate("DROP DATABASE IF EXISTS bokerfi");

            System.out.println("Creating database bokerfi...");
            stmt.executeUpdate("CREATE DATABASE bokerfi");

            System.out.println("Database reset successful.");

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to reset database", e);
        }
    }
}
