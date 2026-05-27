package com.atm;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ATMWithdrawalDemo {

    private static final double INITIAL_BALANCE = 10_000.0;

    public static void main(String[] args) throws InterruptedException {
        Account account = new Account(INITIAL_BALANCE);
        ATMService atmService = new ATMService(account);

        List<Customer> customers = List.of(
                new Customer(atmService, "Alice", 2000),
                new Customer(atmService, "Bob", 3000),
                new Customer(atmService, "Carol", 5000),
                new Customer(atmService, "Dave", 4000),
                new Customer(atmService, "Eve", 1000)
        );

        System.out.println("=== ATM Withdrawal Demo (Multi-threaded) ===");
        System.out.printf("Initial balance: %.2f%n%n", INITIAL_BALANCE);

        int threadCount = customers.size();
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);

        for (Customer customer : customers) {
            executor.submit(() -> {
                try {
                    customer.run();
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executor.shutdown();
        if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
            executor.shutdownNow();
        }

        double finalBalance = account.getBalance();
        double expectedBalance = 0.0;

        System.out.println();
        System.out.println("=== Summary ===");
        System.out.printf("Final balance:    %.2f%n", finalBalance);
        System.out.printf("Expected balance: %.2f%n", expectedBalance);
        System.out.println(finalBalance == expectedBalance
                ? "Result: CORRECT - synchronized withdrawals preserved account integrity."
                : "Result: UNEXPECTED - balance mismatch.");
    }
}
