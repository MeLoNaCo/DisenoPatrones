package org.example.repository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionDB {
    private static final String URL =
            "jdbc:mysql://localhost:3306/restaurante_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private static ConexionDB instancia;

    private ConexionDB() { }

    public static synchronized ConexionDB getInstancia() {
        if (instancia == null) {
            instancia = new ConexionDB();
        }
        return instancia;
    }

    // La firma declara las mismas excepciones que el catch
    // para que los DAOs compilen sin tocarlos.
    public static Connection getConnection()
            throws SQLException, ClassNotFoundException, InstantiationException, IllegalAccessException {
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(
                getInstancia().URL, getInstancia().USER, getInstancia().PASSWORD);
    }
}