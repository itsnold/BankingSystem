package com.bluevault.app;

import com.bluevault.balance.ViewBalance;
import com.bluevault.contract.MenuAction;
import com.bluevault.deposit.CreateDeposit;
import com.bluevault.deposit.Deposit;
import com.bluevault.report.SaveReport;
import com.bluevault.transaction.ViewTransaction;
import com.bluevault.withdraw.Withdraw;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Scanner;

public class BlueVaultApp {

    private static final int MAX_TRANSACTIONS = 100;
    private static final String[] MENU_OPTIONS = {
        "Create Account",
        "Deposit",
        "Withdraw",
        "View Balance",
        "View Transactions",
        "Save Report",
        "Exit"
    };
    private static final DateTimeFormatter TRANSACTION_STAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final Scanner scanner;
    private final CreateDeposit depositPrompt;
    private final ViewBalance viewBalance;
    private final ViewTransaction viewTransaction;
    private final SaveReport reportSaver;
    private final MenuAction[] actions;
    private final String[] transactionHistory;

    private String accountName;
    private double balance;
    private int transactionCount;
    private boolean hasAccount;
    private boolean exitRequested;

    public BlueVaultApp() {
        scanner = new Scanner(System.in);
        depositPrompt = new CreateDeposit();
        viewBalance = new ViewBalance();
        viewTransaction = new ViewTransaction();
        reportSaver = new SaveReport();
        transactionHistory = new String[MAX_TRANSACTIONS];
        actions = new MenuAction[] {
            this::createAccount,
            this::deposit,
            this::withdraw,
            this::showBalance,
            this::showTransactions,
            this::saveReport,
            this::exit
        };
        accountName = "";
        balance = 0.0;
        transactionCount = 0;
        hasAccount = false;
        exitRequested = false;
    }

    public static void main(String[] args) {
        new BlueVaultApp().run();
    }

    public void run() {
        try {
            while (!exitRequested) {
                printMenu();
                int choice = readMenuChoice();

                if (choice < 1 || choice > actions.length) {
                    System.out.println("Invalid option. Please choose a number from the menu.");
                    continue;
                }

                actions[choice - 1].execute();
                System.out.println();
            }
        } finally {
            scanner.close();
        }
    }

    private void printMenu() {
        System.out.println("===== BLUEVAULT MENU =====");
        for (int index = 0; index < MENU_OPTIONS.length; index++) {
            System.out.println((index + 1) + ". " + MENU_OPTIONS[index]);
        }
    }

    private int readMenuChoice() {
        System.out.print("Choose an option: ");
        String input = scanner.nextLine().trim();

        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException exception) {
            return -1;
        }
    }

    private void createAccount() {
        if (hasAccount) {
            System.out.println("An account already exists for " + accountName + ".");
            return;
        }

        System.out.print("Enter account holder name: ");
        String inputName = scanner.nextLine().trim();

        if (inputName.isEmpty()) {
            System.out.println("Account name cannot be empty.");
            return;
        }

        accountName = inputName;
        balance = 0.0;
        transactionCount = 0;
        hasAccount = true;

        addTransaction("Account created for " + accountName);
        System.out.println("Account created successfully for " + accountName + ".");
    }

    private void deposit() {
        if (!requireAccount()) {
            return;
        }

        double amount = depositPrompt.promptDepositAmount(scanner);
        Deposit deposit = new Deposit(balance);
        balance = deposit.applyDeposit(amount);

        addTransaction(String.format(Locale.US, "Deposit: +P%.2f | Balance: P%.2f", amount, balance));
        System.out.println(String.format(Locale.US, "Deposit successful. New balance: P%.2f", balance));
    }

    private void withdraw() {
        if (!requireAccount()) {
            return;
        }

        double amount = depositPrompt.promptAmount(scanner, "How much do you want to withdraw? ");
        Withdraw withdrawal = new Withdraw(balance);

        if (withdrawal.withdraw(amount)) {
            balance = withdrawal.getBalance();
            addTransaction(String.format(Locale.US, "Withdraw: -P%.2f | Balance: P%.2f", amount, balance));
        }

        System.out.println(withdrawal.getStatusMessage());
    }

    private void showBalance() {
        viewBalance.display(accountName, balance, hasAccount);
    }

    private void showTransactions() {
        viewTransaction.display(transactionHistory, transactionCount, hasAccount);
    }

    private void saveReport() {
        if (!requireAccount()) {
            return;
        }

        try {
            Path reportPath = reportSaver.save(accountName, balance, transactionHistory, transactionCount, true);
            System.out.println("Report saved to " + reportPath);
        } catch (IOException exception) {
            System.out.println("Failed to save report: " + exception.getMessage());
        }
    }

    private void exit() {
        exitRequested = true;
        System.out.println("Exiting BlueVault. Goodbye.");
    }

    private boolean requireAccount() {
        if (hasAccount) {
            return true;
        }

        System.out.println("Create an account first.");
        return false;
    }

    private void addTransaction(String entry) {
        if (transactionCount >= transactionHistory.length) {
            System.out.println("Transaction history is full. Latest activity was not recorded.");
            return;
        }

        transactionHistory[transactionCount] =
            TRANSACTION_STAMP.format(LocalDateTime.now()) + " - " + entry;
        transactionCount++;
    }
}
