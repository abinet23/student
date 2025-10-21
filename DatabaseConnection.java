package com.student.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/student_management";
    private static final String USER = "root";
    private static final String PASSWORD = "root";
    
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("[v0] DatabaseConnection - MySQL JDBC Driver loaded successfully");
        } catch (ClassNotFoundException e) {
            System.err.println("[v0] DatabaseConnection - MySQL JDBC Driver not found!");
            throw new RuntimeException("MySQL JDBC Driver not found", e);
        }
    }
    
    public static Connection getConnection() throws SQLException {
        System.out.println("[v0] DatabaseConnection - Attempting to connect to database");
        System.out.println("[v0] DatabaseConnection - URL: " + URL);
        System.out.println("[v0] DatabaseConnection - USER: " + USER);
        
        try {
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("[v0] DatabaseConnection - Connection established successfully");
            System.out.println("[v0] DatabaseConnection - Connection valid: " + conn.isValid(2));
            return conn;
        } catch (SQLException e) {
            System.err.println("[v0] DatabaseConnection - Failed to connect to database!");
            System.err.println("[v0] DatabaseConnection - Error Code: " + e.getErrorCode());
            System.err.println("[v0] DatabaseConnection - SQL State: " + e.getSQLState());
            System.err.println("[v0] DatabaseConnection - Message: " + e.getMessage());
            throw e;
        }
    }
    
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
                System.out.println("[v0] DatabaseConnection - Connection closed");
            } catch (SQLException e) {
                System.err.println("[v0] DatabaseConnection - Error closing connection");
                e.printStackTrace();
            }
        }
    }
}
