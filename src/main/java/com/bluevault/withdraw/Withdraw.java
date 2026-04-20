package com.bluevault.withdraw;

import java.util.Locale;

public class Withdraw {
    private double balance;
    private String statusMessage;

    public Withdraw(double balance) {
        this.balance = balance;
        this.statusMessage = "";
    }

    public boolean withdraw(double amount) {
        if (amount <= 0) {
            statusMessage = "Error: Amount must be greater than 0.";
            return false;
        }

        if (amount > balance) {
            statusMessage = String.format(
                Locale.US,
                "Error: Insufficient balance. Your current balance is P%.2f",
                balance
            );
            return false;
        }

        balance -= amount;
        statusMessage = String.format(
            Locale.US,
            "Withdrawal successful. Your new balance is P%.2f",
            balance
        );
        return true;
    }

    public double getBalance() {
        return balance;
    }

    public String getStatusMessage() {
        return statusMessage;
    }
}
