package com.bluevault.deposit;

import java.util.Scanner;

public class CreateDeposit {

    private static final String INVALID_NUMBER = "Invalid input. Please enter numbers only.";
    private static final String INVALID_AMOUNT = "Amount must be greater than 0.";

    public double promptDepositAmount(Scanner scanner) {
        return promptAmount(scanner, "How much do you want to deposit? ");
    }

    public double promptAmount(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();

            try {
                double amount = Double.parseDouble(input);
                if (amount > 0) {
                    return amount;
                }
                System.out.println(INVALID_AMOUNT);
            } catch (NumberFormatException exception) {
                System.out.println(INVALID_NUMBER);
            }
        }
    }
}
