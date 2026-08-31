package org.example;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class TestConnection {

    public static void main(String[] args) {
        System.out.println("Testing connection to MySQL database...");

        try (Connection conn = DBConnection.getConnection()) {
            if (conn != null) {
                System.out.println(" SUCCESS: Successfully connected to smartpark_campus!");

                // Quick Query Test to verify data access
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT COUNT(*) AS total FROM parking_slots");

                if (rs.next()) {
                    System.out.println(" Database Query Successful! Total parking slots found: " + rs.getInt("total"));
                }
            }
        } catch (SQLException e) {
            System.err.println(" CONNECTION FAILED!");
            System.err.println("Error Message: " + e.getMessage());
            e.printStackTrace();
        }
    }
}