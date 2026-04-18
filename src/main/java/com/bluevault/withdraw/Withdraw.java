package com.bluevault.withdraw;

public class Withdraw {
    private double balance;

    public Withdraw(double balance){
        this.balance = balance;
    }

    public double withdraw(double amount){
        if (amount <= 0){
            System.out.println("Error: Amount must be bigger than 0");
            return balance;
        }

        if (amount > balance) {
            System.out.println("Error: Insufficient balance. Your current balance is " + balance);
            return balance;
        }

        balance = balance - amount;
        System.out.println("Withdrawal Successfull. Your new balance is " + balance);
        return balance;
    }

       public double getBalance(){
        return balance;
       }
        
} 
// Assigned to Ava
