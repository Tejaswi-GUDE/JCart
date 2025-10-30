package com.teju.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;


// A utility class to handle the database connection.
public class DatabaseConnection {
    // Database credentials and URL. Replace with your actual database details.
    private static final String URL = "jdbc:mysql://127.0.0.1:3306/ecommerce";
    private static final String USER = "root"; // Your MySQL username
    private static final String PASSWORD = "WorkingWithData_07"; // Your MySQL password
    private static Connection connection = null;

 // DatabaseConnection.java
    public static Connection getConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
