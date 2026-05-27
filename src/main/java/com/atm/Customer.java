package com.atm;

public class Customer implements Runnable {

    private final ATMService atmService;
    private final Long accountId;
    private final String name;
    private final double amount;
    private Integer sequenceOrder;

    public Customer(ATMService atmService, Long accountId, String name, double amount) {
        this.atmService = atmService;
        this.accountId = accountId;
        this.name = name;
        this.amount = amount;
    }

    public Customer(ATMService atmService, String name, double amount) {
        this(atmService, null, name, amount);
    }

    public String getName() {
        return name;
    }

    public double getAmount() {
        return amount;
    }

    public WithdrawalResult runWithOrder(int order) {
        this.sequenceOrder = order;
        return atmService.withdraw(accountId, name, amount, sequenceOrder);
    }

    @Override
    public void run() {
        if (accountId != null) {
            atmService.withdraw(accountId, name, amount, sequenceOrder);
        } else {
            atmService.withdraw(null, name, amount, null);
        }
    }
}
