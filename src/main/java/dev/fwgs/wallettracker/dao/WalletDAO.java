package dev.fwgs.wallettracker.dao;

import dev.fwgs.wallettracker.model.Currency;
import dev.fwgs.wallettracker.model.Wallet;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class WalletDAO {

    public List<Wallet> findAll() throws SQLException {
        List<Wallet> wallets = new ArrayList<>();
        String sql = "SELECT id, name FROM wallets ORDER BY name ASC";
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                wallets.add(new Wallet(rs.getInt("id"), rs.getString("name")));
            }
        }
        return wallets;
    }

    public Wallet insert(String name) throws SQLException {
        String sql = "INSERT INTO wallets (name) VALUES (?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, name);
            pstmt.executeUpdate();
            try (ResultSet keys = pstmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return new Wallet(keys.getInt(1), name);
                }
            }
        }
        throw new SQLException("Failed to retrieve generated wallet ID.");
    }

    public void delete(int walletId) throws SQLException {
        String sql = "DELETE FROM wallets WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, walletId);
            pstmt.executeUpdate();
        }
    }

    public List<Currency> findAllCurrencies() throws SQLException {
        List<Currency> currencies = new ArrayList<>();
        String sql = "SELECT code, name FROM currencies ORDER BY code ASC";
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                currencies.add(new Currency(rs.getString("code"), rs.getString("name")));
            }
        }
        return currencies;
    }
}