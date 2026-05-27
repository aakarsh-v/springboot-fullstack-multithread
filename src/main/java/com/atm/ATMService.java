package com.atm;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ATMService {

    private final AccountService accountService;
    private final Account legacyAccount;

    @Autowired
    public ATMService(AccountService accountService) {
        this.accountService = accountService;
        this.legacyAccount = null;
    }

    /** For console demo without MySQL. */
    public ATMService(Account legacyAccount) {
        this.accountService = null;
        this.legacyAccount = legacyAccount;
    }

    public WithdrawalResult withdraw(Long accountId, String customerName, double amount, Integer sequenceOrder) {
        String threadName = Thread.currentThread().getName();
        WithdrawalResult result;
        if (accountService != null) {
            result = accountService.withdraw(accountId, customerName, amount, sequenceOrder);
        } else {
            result = withdrawInMemory(customerName, amount, threadName);
        }
        log(threadName, customerName, result.message());
        return result;
    }

    private WithdrawalResult withdrawInMemory(String customerName, double amount, String threadName) {
        try {
            if (amount <= 0) {
                String message = "FAILED - amount must be positive: " + amount;
                return new WithdrawalResult(
                        null, customerName, amount, false, message, legacyAccount.getBalance(), threadName);
            }
            legacyAccount.withdraw(amount);
            String message = String.format(
                    "SUCCESS - withdrew %.2f, balance now %.2f", amount, legacyAccount.getBalance());
            return new WithdrawalResult(
                    null, customerName, amount, true, message, legacyAccount.getBalance(), threadName);
        } catch (InsufficientFundsException e) {
            String message = "FAILED - " + e.getMessage();
            return new WithdrawalResult(
                    null, customerName, amount, false, message, legacyAccount.getBalance(), threadName);
        }
    }

    private static synchronized void log(String threadName, String customerName, String message) {
        System.out.printf("[%s | %s] %s%n", threadName, customerName, message);
    }
}
