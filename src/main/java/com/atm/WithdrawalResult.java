package com.atm;

public record WithdrawalResult(
        Long id,
        String customerName,
        double amount,
        boolean success,
        String message,
        double balanceAfter,
        String threadName
) {}
