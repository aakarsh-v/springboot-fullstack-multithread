package com.atm;

import com.atm.security.SecurityUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/demo")
public class DemoController {

    private static final String LOCK_STRATEGY = "PESSIMISTIC_WRITE";

    private final AccountService accountService;
    private final ATMService atmService;

    public DemoController(AccountService accountService, ATMService atmService) {
        this.accountService = accountService;
        this.atmService = atmService;
    }

    @PostMapping("/run")
    public DemoResponse runDemo() throws InterruptedException {
        Long accountId = accountService.getAccountIdForUser(SecurityUtils.currentUser().getId());
        double initialBalance = accountService.getBalance(accountId);

        List<Customer> customers = List.of(
                new Customer(atmService, accountId, "Alice", 2000),
                new Customer(atmService, accountId, "Bob", 3000),
                new Customer(atmService, accountId, "Carol", 5000),
                new Customer(atmService, accountId, "Dave", 4000),
                new Customer(atmService, accountId, "Eve", 1000)
        );

        List<WithdrawalResult> results = Collections.synchronizedList(new ArrayList<>());
        AtomicInteger orderCounter = new AtomicInteger(0);
        int threadCount = customers.size();
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);

        for (Customer customer : customers) {
            executor.submit(() -> {
                try {
                    int order = orderCounter.incrementAndGet();
                    results.add(customer.runWithOrder(order));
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

        List<Long> ids = results.stream()
                .map(WithdrawalResult::id)
                .filter(id -> id != null)
                .collect(Collectors.toList());
        List<TimelineEvent> timeline = accountService.buildTimeline(ids);
        double finalBalance = accountService.getBalance(accountId);

        return new DemoResponse(initialBalance, finalBalance, List.copyOf(results), timeline, LOCK_STRATEGY);
    }
}
