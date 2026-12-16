package dev.fwgs.wallettracker.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
    private static final String URL = "jdbc:sqlite:wallet_tracker.db";

    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(URL);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }

    public static void initDatabase() {
        String createWallets = """
            CREATE TABLE IF NOT EXISTS wallets (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL UNIQUE
            );""";
        String createCurrencies = """
            CREATE TABLE IF NOT EXISTS currencies (
                code TEXT PRIMARY KEY,
                name TEXT
            );""";
        String createTransactions = """
            CREATE TABLE IF NOT EXISTS transactions (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                wallet_id INTEGER NOT NULL,
                currency_code TEXT NOT NULL,
                amount REAL NOT NULL,
                description TEXT,
                date TEXT NOT NULL,
                FOREIGN KEY (wallet_id) REFERENCES wallets(id) ON DELETE CASCADE,
                FOREIGN KEY (currency_code) REFERENCES currencies(code)
            );""";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;"); // importante in SQLite!
            stmt.execute(createWallets);
            stmt.execute(createCurrencies);
            stmt.execute(createTransactions);
            stmt.execute("""
                INSERT OR IGNORE INTO currencies (code, name) VALUES
                ('EUR', 'Euro'), ('USD', 'US Dollar'), ('GBP', 'British Pound'), ('RON', 'Romanian Leu');
            """);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}