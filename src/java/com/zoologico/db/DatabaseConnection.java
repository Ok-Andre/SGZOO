package com.zoologico.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/zoo?useSSL=false&serverTimezone=America/Mexico_City";
    private static final String USER = "root";
    private static final String PASSWORD = "";
    
    private static final Logger logger = Logger.getLogger(DatabaseConnection.class.getName());

    public static Connection getConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
            logger.info("✅ Conexión creada a la BD 'zoo'");
            return connection;
        } catch (ClassNotFoundException e) {
            logger.log(Level.SEVERE, "❌ Error: MySQL Driver no encontrado", e);
            return null;
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "❌ Error al conectar a la BD 'zoo'", e);
            return null;
        }
    }
    
    public static void closeResources(Connection conn, Statement stmt, ResultSet rs) {
        try { if (rs != null) rs.close(); } catch (SQLException e) {}
        try { if (stmt != null) stmt.close(); } catch (SQLException e) {}
        try { if (conn != null) conn.close(); } catch (SQLException e) {}
    }
    
    public static void closeResources(Connection conn, Statement stmt) {
        closeResources(conn, stmt, null);
    }
    
    public static void closeResources(Connection conn) {
        closeResources(conn, null, null);
    }
}