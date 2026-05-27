package com.atm;

public class Account {

    private double balance;

    public Account(double initialBalance) {
        if (initialBalance < 0) {
            throw new IllegalArgumentException("Initial balance cannot be negative");
        }
        this.balance = initialBalance;
    }

    public synchronized boolean withdraw(double amount) {
        if (amount <= 0) {
            return false;
        }
        if (balance < amount) {
            throw new InsufficientFundsException(
                    String.format("Insufficient funds: balance=%.2f, requested=%.2f", balance, amount));
        }
        balance -= amount;
        return true;
    }

    public synchronized double getBalance() {
        return balance;
    }

    public synchronized void reset(double newBalance) {
        if (newBalance < 0) {
            throw new IllegalArgumentException("Balance cannot be negative");
        }
        this.balance = newBalance;
    }
}
