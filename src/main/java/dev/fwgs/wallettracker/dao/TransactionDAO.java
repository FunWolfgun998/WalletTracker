package dev.fwgs.wallettracker.dao;

import dev.fwgs.wallettracker.model.Transaction;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {

    public void insert(Transaction t) throws SQLException {
        String sql = "INSERT INTO transactions (wallet_id, currency_code, amount, description, date) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, t.getWalletId());
            pstmt.setString(2, t.getCurrencyCode());
            pstmt.setDouble(3, t.getAmount());
            pstmt.setString(4, t.getDescription());
            pstmt.setString(5, t.getDate().toString());
            pstmt.executeUpdate();
        }
    }

    public List<Transaction> findByWalletId(int walletId) throws SQLException {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE wallet_id = ? ORDER BY date DESC";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, walletId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(new Transaction(
                        rs.getInt("id"),
                        rs.getInt("wallet_id"),
                        rs.getString("currency_code"),
                        rs.getDouble("amount"),
                        rs.getString("description"),
                        LocalDate.parse(rs.getString("date"))
                ));
            }
        }
        return list;
    }

    public void delete(int transactionId) throws SQLException {
        String sql = "DELETE FROM transactions WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, transactionId);
            pstmt.executeUpdate();
        }
    }
}