package dev.fwgs.wallettracker.controllers;

import dev.fwgs.wallettracker.model.Transaction;
import dev.fwgs.wallettracker.model.Wallet;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.AnchorPane;

import java.math.BigDecimal;
import java.util.List;

public class WalletController {

    @FXML private ListView<Wallet> lst_wallets;
    @FXML private Label lbl_walletSummaryName;
    @FXML private ListView<String> lst_balances;
    @FXML private ChoiceBox<String> chc_currencySummary;
    @FXML private LineChart<String, Number> chr_statistics;
    @FXML private ListView<Transaction> lst_transactions;
    @FXML private AnchorPane pnl_details;

    @FXML private Button btnAddWallet;
    @FXML private Button btnEditWallet;
    @FXML private Button btnRemoveWallet;

    private final WalletService walletService = new WalletService(); // Your backend client/service
    private final ObservableList<Wallet> wallets = FXCollections.observableArrayList();
    private final ObservableList<Transaction> transactions = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        lst_wallets.setItems(wallets);
        lst_transactions.setItems(transactions);

        chc_currencySummary.setItems(FXCollections.observableArrayList("EUR", "USD", "GBP"));
        chc_currencySummary.setValue("EUR");

        // React when the user selects a wallet
        lst_wallets.getSelectionModel().selectedItemProperty().addListener((obs, oldWallet, selected) -> {
            if (selected != null) {
                loadWalletDetails(selected, chc_currencySummary.getValue());
            }
        });

        // React when the summary currency changes
        chc_currencySummary.getSelectionModel().selectedItemProperty().addListener((obs, oldCurr, newCurr) -> {
            Wallet selected = lst_wallets.getSelectionModel().getSelectedItem();
            if (selected != null && newCurr != null) {
                loadWalletDetails(selected, newCurr);
            }
        });

        // React when a transaction is selected
        lst_transactions.getSelectionModel().selectedItemProperty().addListener((obs, oldTx, selectedTx) -> {
            renderTransactionDetails(selectedTx);
        });

        loadWalletsAsync();
    }

    @FXML
    private void onAddWallet() {
        // Open dialog or call backend to create a wallet, then refresh lst_wallets
    }

    @FXML
    private void onRefreshWallet() {
        Wallet selected = lst_wallets.getSelectionModel().getSelectedItem();
        if (selected != null) {
            loadWalletDetails(selected, chc_currencySummary.getValue());
        }
    }

    @FXML
    private void onDeleteWallet() {
        Wallet selected = lst_wallets.getSelectionModel().getSelectedItem();
        if (selected != null) {
            wallets.remove(selected);
        }
    }