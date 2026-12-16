package dev.fwgs.wallettracker.model;

public class Wallet {
    private int id;
    private String name;

    // Costruttore per quando lo crei da zero (l'id lo darà il DB)
    public Wallet(String name) {
        this.name = name;
    }

    // Costruttore per quando lo leggi dal DB
    public Wallet(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    @Override
    public String toString() {
        return name;
    }
}