package com.bluevault.app;

import com.bluevault.deposit.Deposit;
import com.bluevault.report.SaveReport;
import com.bluevault.withdraw.Withdraw;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class BlueVaultSession {

    private static final int MAX_TRANSACTIONS = 100;
    private static final DateTimeFormatter TRANSACTION_STAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final StringProperty accountName;
    private final StringProperty email;
    private final StringProperty password;
    private final DoubleProperty balance;
    private final BooleanProperty loggedIn;
    private final ObservableList<String> transactionHistory;

    public BlueVaultSession() {
        accountName = new SimpleStringProperty("");
        email = new SimpleStringProperty("");
        password = new SimpleStringProperty("");
        balance = new SimpleDoubleProperty(0.0);
        loggedIn = new SimpleBooleanProperty(false);
        transactionHistory = FXCollections.observableArrayList();
    }

    public void createAccount(String name, String accountEmail, String accountPassword) {
        accountName.set(name);
        email.set(accountEmail);
        password.set(accountPassword);
        balance.set(0.0);
        transactionHistory.clear();
        loggedIn.set(true);
        addTransaction("Account created for " + name);
    }

    public void reset() {
        accountName.set("");
        email.set("");
        password.set("");
        balance.set(0.0);
        transactionHistory.clear();
        loggedIn.set(false);
    }

    public double deposit(double amount) {
        Deposit deposit = new Deposit(balance.get());
        double updatedBalance = deposit.applyDeposit(amount);
        balance.set(updatedBalance);
        addTransaction(String.format(Locale.US, "Deposit: +P%.2f | Balance: P%.2f", amount, updatedBalance));
        return updatedBalance;
    }

    public String withdraw(double amount) {
        Withdraw withdraw = new Withdraw(balance.get());
        boolean successful = withdraw.withdraw(amount);

        if (successful) {
            balance.set(withdraw.getBalance());
            addTransaction(String.format(Locale.US, "Withdraw: -P%.2f | Balance: P%.2f", amount, balance.get()));
        }

        return withdraw.getStatusMessage();
    }

    public Path saveReport(SaveReport reportSaver) throws IOException {
        String[] historyArray = transactionHistory.toArray(String[]::new);
        return reportSaver.save(accountName.get(), balance.get(), historyArray, historyArray.length, loggedIn.get());
    }

    public StringProperty accountNameProperty() {
        return accountName;
    }

    public StringProperty emailProperty() {
        return email;
    }

    public StringProperty passwordProperty() {
        return password;
    }

    public DoubleProperty balanceProperty() {
        return balance;
    }

    public BooleanProperty loggedInProperty() {
        return loggedIn;
    }

    public ObservableList<String> getTransactionHistory() {
        return transactionHistory;
    }

    private void addTransaction(String entry) {
        if (transactionHistory.size() >= MAX_TRANSACTIONS) {
            return;
        }

        transactionHistory.add(TRANSACTION_STAMP.format(LocalDateTime.now()) + " - " + entry);
    }
}
