package com.pharmacie.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    // >>> Adaptez ces 3 valeurs à votre installation MySQL <<<
    private static final String URL  = "jdbc:mysql://localhost:3306/pharmacie_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "pharma";
    private static final String PASSWORD = "pharma123";

    private DBConnection() { }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
