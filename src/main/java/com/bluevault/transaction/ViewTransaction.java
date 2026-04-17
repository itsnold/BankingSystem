package com.bluevault.transaction;

private static void viewTransactions() {
    System.out.println("\n===== TRANSACTION HISTORY =====");
    String[] history = userAccount.getHistory(); //gets transaction history array in account constructor (change if necessary)
    int count = userAccount.getHistorySize();  // gets how many transactions have been made in the account(change if necessary)

    if (count == 0) {
        System.out.println("No transactions found for this account.");
    } else {
       
        for (int i = 0; i < count; i++) { // Display
            System.out.println("[" + (i + 1) + "] " + history[i]);
        }
    }
    System.out.println("===============================");
}