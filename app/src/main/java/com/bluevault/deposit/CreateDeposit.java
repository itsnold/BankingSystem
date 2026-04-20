package com.bluevault.deposit;

public class CreateDeposit {

    private static final String INVALID_NUMBER = "Invalid input. Please enter numbers only.";
    private static final String INVALID_AMOUNT = "Amount must be greater than 0.";

    public double parseAmount(String input) {
        String trimmedInput = input == null ? "" : input.trim();

        try {
            double amount = Double.parseDouble(trimmedInput);
            if (amount > 0) {
                return amount;
            }
            throw new IllegalArgumentException(INVALID_AMOUNT);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(INVALID_NUMBER);
        }
    }
}
