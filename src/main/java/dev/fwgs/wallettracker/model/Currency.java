package dev.fwgs.wallettracker.model;

public class Currency {
    private String code; // es. "EUR"
    private String name; // es. "Euro"

    public Currency(String code, String name) {
        this.code = code.toUpperCase();
        this.name = name;
    }

    public String getCode() { return code; }
    public String getName() { return name; }

    @Override
    public String toString() {
        return code; // utile per i menu a tendina (ComboBox) di JavaFX
    }
}