package com.atm;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "withdrawals")
public class WithdrawalEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private AccountEntity account;

    @Column(name = "customer_name", nullable = false, length = 100)
    private String customerName;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false)
    private boolean success;

    @Column(nullable = false, length = 500)
    private String message;

    @Column(name = "balance_after", nullable = false, precision = 15, scale = 2)
    private BigDecimal balanceAfter;

    @Column(name = "thread_name", nullable = false, length = 100)
    private String threadName;

    @Column(name = "started_at", nullable = false)
    private Instant startedAt;

    @Column(name = "finished_at", nullable = false)
    private Instant finishedAt;

    @Column(name = "sequence_order")
    private Integer sequenceOrder;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected WithdrawalEntity() {}

    public WithdrawalEntity(
            AccountEntity account,
            String customerName,
            BigDecimal amount,
            boolean success,
            String message,
            BigDecimal balanceAfter,
            String threadName,
            Instant startedAt,
            Instant finishedAt,
            Integer sequenceOrder) {
        this.account = account;
        this.customerName = customerName;
        this.amount = amount;
        this.success = success;
        this.message = message;
        this.balanceAfter = balanceAfter;
        this.threadName = threadName;
        this.startedAt = startedAt;
        this.finishedAt = finishedAt;
        this.sequenceOrder = sequenceOrder;
        this.createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Long getAccountId() {
        return account.getId();
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public BigDecimal getBalanceAfter() {
        return balanceAfter;
    }

    public String getThreadName() {
        return threadName;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public Instant getFinishedAt() {
        return finishedAt;
    }

    public Integer getSequenceOrder() {
        return sequenceOrder;
    }

    public void setSequenceOrder(Integer sequenceOrder) {
        this.sequenceOrder = sequenceOrder;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
