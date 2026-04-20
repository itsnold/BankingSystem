package com.bluevault.deposit;

// Assigned to Rovid
import java.util.Scanner;

public class CreateDeposit {

    private static final String PROMPT = "How much do you want to deposit? ";
    private static final String INVALID_NUMBER = "Invalid input. Please enter numbers only.";
    private static final String INVALID_AMOUNT = "Amount must be greater than 0.";
    private static final String SUCCESS = "Deposit successful! Amount deposited: ";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        double depositAmount = readValidDeposit(scanner);
        System.out.println(SUCCESS + formatAmount(depositAmount));
        scanner.close();
    }

    private static double readValidDeposit(Scanner scanner) {
        while (true) {
            System.out.print(PROMPT);

            if (scanner.hasNextDouble()) {
                double amount = scanner.nextDouble();
                if (amount > 0) {
                    return amount;
                }
                System.out.println(INVALID_AMOUNT);
            } else {
                System.out.println(INVALID_NUMBER);
                scanner.next();
            }
        }
    }

    private static String formatAmount(double amount) {
        return String.format("%.2f", amount);
    }
}