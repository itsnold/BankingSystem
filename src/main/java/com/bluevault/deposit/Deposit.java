package com.bluevault.deposit;

public class Deposit {

    private double currentBalance;

    public Deposit(double initialBalance) {
        currentBalance = initialBalance;
    }

    public double applyDeposit(double depositAmount) {
        if (depositAmount <= 0) {
            return currentBalance;
        }

        currentBalance += depositAmount;
        return currentBalance;
    }

    public double getCurrentBalance() {
        return currentBalance;
    }
}
