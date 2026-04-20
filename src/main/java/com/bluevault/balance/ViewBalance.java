package com.bluevault.balance;

import java.util.Locale;

public class ViewBalance {

    public void display(String accountName, double balance, boolean hasAccount) {
        System.out.println(render(accountName, balance, hasAccount));
    }

    public String render(String accountName, double balance, boolean hasAccount) {
        if (!hasAccount) {
            return "Error: No account found.";
        }

        return String.format(
            Locale.US,
            "===== CURRENT BALANCE =====%nAccount Name: %s%nCurrent Account Balance: P%.2f%n===========================",
            accountName,
            balance
        );
    }
}
