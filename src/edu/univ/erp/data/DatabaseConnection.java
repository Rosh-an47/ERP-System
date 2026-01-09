package edu.univ.erp.data;

import java.sql.*;
import edu.univ.erp.util.*;

public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/";
    private static final String USERNAME = "root";
    private static final String PASSWORD = Environment.DB_PASSWORD;

    public static Connection getConnection(String database) throws SQLException {
        return DriverManager.getConnection(URL + database, USERNAME, PASSWORD);
    }
}
