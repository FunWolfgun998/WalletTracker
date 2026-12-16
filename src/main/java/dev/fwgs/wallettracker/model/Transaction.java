package dev.fwgs.wallettracker.model;

import java.time.LocalDate;

public class Transaction {
    private int id;
    private int walletId;
    private String currencyCode;
    private double amount; // per app più grandi meglio BigDecimal, per iniziare double va bene
    private String description;
    private LocalDate date;

    public Transaction(int id, int walletId, String currencyCode, double amount, String description, LocalDate date) {
        if (amount == 0) throw new IllegalArgumentException("Amount cannot be 0");
        this.id = id;
        this.walletId = walletId;
        this.currencyCode = currencyCode.toUpperCase();
        this.amount = amount;
        this.description = description;
        this.date = date;
    }

    // Costruttore per nuova transazione (senza id)
    public Transaction(int walletId, String currencyCode, double amount, String description, LocalDate date) {
        this(0, walletId, currencyCode, amount, description, date);
    }

    public int getId() { return id; }
    public int getWalletId() { return walletId; }
    public String getCurrencyCode() { return currencyCode; }
    public double getAmount() { return amount; }
    public String getDescription() { return description; }
    public LocalDate getDate() { return date; }
}