package com.bluevault.balance;

private static void ViewBalance() {
   if (userAccount != null) { // if walay account di mag run
        System.out.println("\n----------------------------");
        System.out.println("Current Account Balance: P" + userAccount.getBalance()); // when getting balance on account constructor(change if necessary)
        System.out.println("----------------------------");
    } else {
        System.out.println("Error: No account found.");
    }
}