package dev.fwgs.wallettracker.controllers;

import dev.fwgs.wallettracker.dao.TransactionDAO;
import dev.fwgs.wallettracker.dao.WalletDAO;
import dev.fwgs.wallettracker.model.Currency;
import dev.fwgs.wallettracker.model.Transaction;
import dev.fwgs.wallettracker.model.Wallet;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.AnchorPane;

import java.sql.SQLException;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class WalletController {

    @FXML private ListView<Wallet> lst_wallets;
    @FXML private Label lbl_walletSummaryName;
    @FXML private ListView<String> lst_balances;
    @FXML private ChoiceBox<Currency> chc_currencySummary;
    @FXML private LineChart<String, Number> chr_statistics;
    @FXML private ListView<Transaction> lst_transactions;
    @FXML private AnchorPane pnl_details;

    private final WalletDAO walletDAO = new WalletDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();

    private final ObservableList<Wallet> wallets = FXCollections.observableArrayList();
    private final ObservableList<Currency> currencies = FXCollections.observableArrayList();
    private final ObservableList<Transaction> currentTransactions = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        lst_wallets.setItems(wallets);
        lst_transactions.setItems(currentTransactions);
        chc_currencySummary.setItems(currencies);

        lst_wallets.getSelectionModel().selectedItemProperty().addListener((obs, oldWallet, newWallet) -> {
            if (newWallet != null) {
                loadTransactionsForWallet(newWallet);
            } else {
                clearWalletView();
            }
        });

        chc_currencySummary.getSelectionModel().selectedItemProperty().addListener((obs, oldCurr, newCurr) -> {
            Wallet selectedWallet = lst_wallets.getSelectionModel().getSelectedItem();
            if (selectedWallet != null) {
                refreshSummaryAndChart(selectedWallet, currentTransactions, newCurr);
            }
        });

        lst_transactions.getSelectionModel().selectedItemProperty().addListener((obs, oldTx, newTx) -> {
            renderTransactionDetails(newTx);
        });

        loadInitialDataAsync();
    }

    @FXML
    private void onAddWallet() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("New Wallet");
        dialog.setHeaderText("Create a new wallet");
        dialog.setContentText("Name:");

        Optional<String> result = dialog.showAndWait();
        result.map(String::trim)
                .filter(name -> !name.isEmpty())
                .ifPresent(this::createWalletAsync);
    }

    @FXML
    private void onDeleteWallet() {
        Wallet selected = lst_wallets.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }

        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws Exception {
                walletDAO.delete(selected.getId());
                return null;
            }
        };

        task.setOnSucceeded(e -> {
            wallets.remove(selected);
            if (wallets.isEmpty()) {
                clearWalletView();
            } else {
                lst_wallets.getSelectionModel().selectFirst();
            }
        });

        task.setOnFailed(e -> showError("Could not delete wallet", task.getException()));
        new Thread(task, "delete-wallet-thread").start();
    }

    private void loadInitialDataAsync() {
        Task<InitialData> task = new Task<>() {
            @Override
            protected InitialData call() throws Exception {
                List<Wallet> loadedWallets = walletDAO.findAll();
                List<Currency> loadedCurrencies = walletDAO.findAllCurrencies();
                return new InitialData(loadedWallets, loadedCurrencies);
            }
        };

        task.setOnSucceeded(e -> {
            InitialData data = task.getValue();
            currencies.setAll(data.currencies());
            if (!currencies.isEmpty() && chc_currencySummary.getValue() == null) {
                chc_currencySummary.getSelectionModel().selectFirst();
            }

            wallets.setAll(data.wallets());
            if (!wallets.isEmpty()) {
                lst_wallets.getSelectionModel().selectFirst();
            } else {
                clearWalletView();
            }
        });

        task.setOnFailed(e -> showError("Failed to load database data", task.getException()));
        new Thread(task, "init-data-thread").start();
    }

    private void createWalletAsync(String name) {
        Task<Wallet> task = new Task<>() {
            @Override
            protected Wallet call() throws Exception {
                return walletDAO.insert(name);
            }
        };

        task.setOnSucceeded(e -> {
            Wallet created = task.getValue();
            wallets.add(created);
            lst_wallets.getSelectionModel().select(created);
        });

        task.setOnFailed(e -> showError("Could not create wallet", task.getException()));
        new Thread(task, "create-wallet-thread").start();
    }

    private void loadTransactionsForWallet(Wallet wallet) {
        lbl_walletSummaryName.setText(wallet.getName());
        renderTransactionDetails(null);

        Task<List<Transaction>> task = new Task<>() {
            @Override
            protected List<Transaction> call() throws Exception {
                return transactionDAO.findByWalletId(wallet.getId());
            }
        };

        task.setOnSucceeded(e -> {
            List<Transaction> txs = task.getValue();
            currentTransactions.setAll(txs);
            refreshSummaryAndChart(wallet, txs, chc_currencySummary.getValue());
        });

        task.setOnFailed(e -> showError("Failed to load transactions", task.getException()));
        new Thread(task, "load-transactions-thread").start();
    }

    private void refreshSummaryAndChart(Wallet wallet, List<Transaction> txs, Currency selectedCurrency) {
        lbl_walletSummaryName.setText(wallet.getName());

        // Group totals per currencyCode
        Map<String, Double> totalsByCurrency = new LinkedHashMap<>();
        for (Transaction tx : txs) {
            totalsByCurrency.merge(tx.getCurrencyCode(), tx.getAmount(), Double::sum);
        }

        List<String> balanceLines = totalsByCurrency.entrySet().stream()
                .map(entry -> String.format(Locale.US, "%s: %.2f", entry.getKey(), entry.getValue()))
                .collect(Collectors.toList());
        lst_balances.setItems(FXCollections.observableArrayList(balanceLines));

        // Update LineChart using selected currency (or all transactions if none selected)
        String filterCode = selectedCurrency != null ? selectedCurrency.getCode() : null;
        List<Transaction> chartSource = txs.stream()
                .filter(tx -> filterCode == null || tx.getCurrencyCode().equalsIgnoreCase(filterCode))
                .sorted(Comparator.comparing(Transaction::getDate))
                .toList();

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName(filterCode != null ? filterCode : "Balance");

        double runningTotal = 0.0;
        for (Transaction tx : chartSource) {
            runningTotal += tx.getAmount();
            series.getData().add(new XYChart.Data<>(tx.getDate().toString(), runningTotal));
        }
        chr_statistics.getData().setAll(series);
    }

    private void renderTransactionDetails(Transaction tx) {
        pnl_details.getChildren().clear();
        if (tx == null) {
            return;
        }
        String text = String.format(Locale.US, "%s | %s | %.2f %s",
                tx.getDate(), tx.getDescription(), tx.getAmount(), tx.getCurrencyCode());
        Label detailsLabel = new Label(text);
        AnchorPane.setTopAnchor(detailsLabel, 12.0);
        AnchorPane.setLeftAnchor(detailsLabel, 12.0);
        pnl_details.getChildren().add(detailsLabel);
    }

    private void clearWalletView() {
        lbl_walletSummaryName.setText("No Wallet Selected");
        lst_balances.getItems().clear();
        currentTransactions.clear();
        chr_statistics.getData().clear();
        renderTransactionDetails(null);
    }

    private void showError(String header, Throwable ex) {
        Platform.runLater(() -> {
            if (ex != null) {
                ex.printStackTrace();
            }
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText(header);
            alert.setContentText(ex != null && ex.getMessage() != null ? ex.getMessage() : "Unexpected error");
            alert.showAndWait();
        });
    }

    private record InitialData(List<Wallet> wallets, List<Currency> currencies) {}
}