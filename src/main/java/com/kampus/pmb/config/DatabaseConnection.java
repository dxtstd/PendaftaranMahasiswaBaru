package com.kampus.pmb.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseConnection {

    private static final String URL = "jdbc:mysql://172.21.1.5:23306/db_pmb?serverTimezone=Asia/Jakarta&allowPublicKeyRetrieval=true&useSSL=false";
    private static final String USER = "app_pmb";
    private static final String PASSWORD = "PmbApp_2026!";

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
