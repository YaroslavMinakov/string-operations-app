package org.example;

import java.sql.*;

public class DatabaseManager {

    private Connection connection;
    private static final String URL = "jdbc:mysql://localhost:3306/string_processor";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "password";

    public void connect() {
        try {
            connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
            System.out.println("Успешное подключение к базе данных!");
        } catch (SQLException e) {
            System.out.println("Ошибка подключения к базе данных: " + e.getMessage());
        }
    }

    public void disconnect() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Отключение от базы данных...");
            }
        } catch (SQLException e) {
            System.out.println("Ошибка при отключении: " + e.getMessage());
        }
    }

    public void showAllTables() throws SQLException {
        DatabaseMetaData metaData = connection.getMetaData();
        ResultSet tables = metaData.getTables(null, null, "%", new String[]{"TABLE"});

        System.out.println("Таблицы в базе данных:");
        while (tables.next()) {
            String tableName = tables.getString("TABLE_NAME");
            System.out.println("- " + tableName);
        }
    }

    public void createStringsTable() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS string_operations (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "operation_type VARCHAR(50), " +
                "string1 TEXT, " +
                "string2 TEXT, " +
                "length1 INT, " +
                "length2 INT, " +
                "concatenated TEXT, " +
                "are_equal BOOLEAN, " +
                "comparison_result INT, " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(sql);
        }
    }

    public void saveStrings(String str1, String str2) throws SQLException {
        String sql = "INSERT INTO string_operations (operation_type, string1, string2) VALUES (?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, "STRING_INPUT");
            pstmt.setString(2, str1);
            pstmt.setString(3, str2);
            pstmt.executeUpdate();
        }
    }

    public void saveLengths(int len1, int len2) throws SQLException {
        String sql = "INSERT INTO string_operations (operation_type, length1, length2) VALUES (?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, "LENGTH_CALCULATION");
            pstmt.setInt(2, len1);
            pstmt.setInt(3, len2);
            pstmt.executeUpdate();
        }
    }

    public void saveConcatenation(String concatenated) throws SQLException {
        String sql = "INSERT INTO string_operations (operation_type, concatenated) VALUES (?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, "CONCATENATION");
            pstmt.setString(2, concatenated);
            pstmt.executeUpdate();
        }
    }

    public void saveComparison(boolean areEqual, int comparison) throws SQLException {
        String sql = "INSERT INTO string_operations (operation_type, are_equal, comparison_result) VALUES (?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, "COMPARISON");
            pstmt.setBoolean(2, areEqual);
            pstmt.setInt(3, comparison);
            pstmt.executeUpdate();
        }
    }

    public Connection getConnection() {
        return connection;
    }
}
