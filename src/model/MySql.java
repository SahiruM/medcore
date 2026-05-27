package model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

/**
 *
 * @author meji
 */
public class MySql {
    
    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/medcore";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "2003";
    private static Connection connection;
    
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(
                    valueOrDefault(System.getenv("MEDCORE_DB_URL"), DEFAULT_URL),
                    valueOrDefault(System.getenv("MEDCORE_DB_USER"), DEFAULT_USER),
                    valueOrDefault(System.getenv("MEDCORE_DB_PASSWORD"), DEFAULT_PASSWORD)
            );
        } catch (Exception e) {
            e.printStackTrace(); 
        }
    }

    private static String valueOrDefault(String value, String defaultValue) {
        return value == null || value.trim().isEmpty() ? defaultValue : value;
    }

    public static Connection getConnection() {
        if (connection == null) {
            throw new IllegalStateException("Database connection is not available. Check MySQL and MEDCORE_DB_* settings.");
        }
        return connection;
    }

    public static PreparedStatement prepare(String query, Object... parameters) throws Exception {
        PreparedStatement statement = getConnection().prepareStatement(query);
        for (int i = 0; i < parameters.length; i++) {
            statement.setObject(i + 1, parameters[i]);
        }
        return statement;
    }

    public static ResultSet query(String query, Object... parameters) throws Exception {
        return prepare(query, parameters).executeQuery();
    }

    public static int update(String query, Object... parameters) throws Exception {
        try (PreparedStatement statement = prepare(query, parameters)) {
            return statement.executeUpdate();
        }
    }

    public static ResultSet execute(String query) throws Exception{

            Statement statement = getConnection().createStatement();

            if (query.startsWith("SELECT")) {
                return statement.executeQuery(query);
            } else {
                statement.executeUpdate(query);
                return null;
            }

    }
    
}
