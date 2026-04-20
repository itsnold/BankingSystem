package com.bluevault.deposit;

// Assigned to Rovid

public class Deposit {

    private double currentBalance;

    public Deposit(double initialBalance) {
        currentBalance = initialBalance;
    }

    public double applyDeposit(double depositAmount) {
        currentBalance += depositAmount;
        logTransaction(depositAmount);
        return currentBalance;
    }

    public double getCurrentBalance() {
        return currentBalance;
    }

    private void logTransaction(double depositAmount) {
        System.out.println(String.format("Transaction recorded: +%.2f", depositAmount));
    }
}