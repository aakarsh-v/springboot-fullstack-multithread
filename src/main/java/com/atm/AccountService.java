package com.atm;

import com.atm.security.SecurityUtils;
import com.atm.security.UserPrincipal;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final WithdrawalRepository withdrawalRepository;
    private final UserRepository userRepository;

    public AccountService(
            AccountRepository accountRepository,
            WithdrawalRepository withdrawalRepository,
            UserRepository userRepository) {
        this.accountRepository = accountRepository;
        this.withdrawalRepository = withdrawalRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public AccountResponse getMyAccount() {
        AccountEntity account = accountForCurrentUser();
        return toAccountResponse(account);
    }

    @Transactional
    public AccountResponse updateMyAccount(AccountUpdateRequest request) {
        UserPrincipal principal = SecurityUtils.currentUser();
        AccountEntity account = findAccountForUpdate(requireAccountId(principal));
        double newBalance = request.balance();
        if (newBalance < 0) {
            throw new IllegalArgumentException("Balance cannot be negative");
        }
        if (principal.getRole() != Role.ADMIN && newBalance != AtmConfig.DEFAULT_INITIAL_BALANCE) {
            throw new AccessDeniedException("Users may only reset balance to " + AtmConfig.DEFAULT_INITIAL_BALANCE);
        }
        account.setBalance(BigDecimal.valueOf(newBalance));
        accountRepository.save(account);
        return toAccountResponse(account);
    }

    @Transactional
    public AccountResponse resetMyAccount() {
        return updateMyAccount(new AccountUpdateRequest(AtmConfig.DEFAULT_INITIAL_BALANCE));
    }

    @Transactional(readOnly = true)
    public List<WithdrawalResult> listWithdrawals(Long accountIdFilter) {
        UserPrincipal principal = SecurityUtils.currentUser();
        if (principal.getRole() == Role.ADMIN && accountIdFilter != null) {
            return withdrawalRepository.findByAccount_IdOrderByCreatedAtDesc(accountIdFilter).stream()
                    .map(this::toResult)
                    .toList();
        }
        if (principal.getRole() == Role.ADMIN) {
            return withdrawalRepository.findAllByOrderByCreatedAtDesc().stream()
                    .map(this::toResult)
                    .toList();
        }
        Long accountId = requireAccountId(principal);
        return withdrawalRepository.findByAccount_IdOrderByCreatedAtDesc(accountId).stream()
                .map(this::toResult)
                .toList();
    }

    @Transactional(readOnly = true)
    public WithdrawalResult getWithdrawal(Long id) {
        WithdrawalEntity entity = findWithdrawalForAccess(id);
        return toResult(entity);
    }

    @Transactional
    public WithdrawalResult createWithdrawal(WithdrawRequest request) {
        Long accountId = requireAccountId(SecurityUtils.currentUser());
        return withdraw(accountId, request.customerName(), request.amount(), null);
    }

    @Transactional
    public WithdrawalResult updateWithdrawal(Long id, WithdrawalUpdateRequest request) {
        WithdrawalEntity entity = findWithdrawalForAccess(id);
        entity.setCustomerName(request.customerName());
        return toResult(withdrawalRepository.save(entity));
    }

    @Transactional
    public void deleteWithdrawal(Long id) {
        WithdrawalEntity entity = findWithdrawalForAccess(id);
        withdrawalRepository.delete(entity);
    }

    @Transactional
    public WithdrawalResult withdraw(Long accountId, String customerName, double amount, Integer sequenceOrder) {
        Instant startedAt = Instant.now();
        String threadName = Thread.currentThread().getName();
        AccountEntity account = findAccountForUpdate(accountId);
        BigDecimal amountBd = BigDecimal.valueOf(amount);
        BigDecimal balance = account.getBalance();

        if (amount <= 0) {
            String message = "FAILED - amount must be positive: " + amount;
            return saveAndReturn(account, customerName, amountBd, false, message, balance, threadName, startedAt, sequenceOrder);
        }

        if (balance.compareTo(amountBd) < 0) {
            String message = String.format(
                    "FAILED - Insufficient funds: balance=%.2f, requested=%.2f",
                    balance.doubleValue(), amount);
            return saveAndReturn(account, customerName, amountBd, false, message, balance, threadName, startedAt, sequenceOrder);
        }

        BigDecimal newBalance = balance.subtract(amountBd);
        account.setBalance(newBalance);
        accountRepository.save(account);
        String message = String.format(
                "SUCCESS - withdrew %.2f, balance now %.2f", amount, newBalance.doubleValue());
        return saveAndReturn(account, customerName, amountBd, true, message, newBalance, threadName, startedAt, sequenceOrder);
    }

    @Transactional(readOnly = true)
    public double getBalance(Long accountId) {
        return accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalStateException("Account not found"))
                .getBalance()
                .doubleValue();
    }

    @Transactional(readOnly = true)
    public Long getAccountIdForUser(Long userId) {
        return accountRepository.findByUser_Id(userId)
                .map(AccountEntity::getId)
                .orElseThrow(() -> new IllegalStateException("Account not found for user"));
    }

    @Transactional(readOnly = true)
    public List<TimelineEvent> buildTimeline(List<Long> withdrawalIds) {
        return withdrawalRepository.findAllById(withdrawalIds).stream()
                .sorted(Comparator.comparing(w -> w.getSequenceOrder() != null ? w.getSequenceOrder() : Integer.MAX_VALUE))
                .map(w -> new TimelineEvent(
                        w.getCustomerName(),
                        w.getThreadName(),
                        w.getStartedAt(),
                        w.getFinishedAt(),
                        w.isSuccess(),
                        w.getFinishedAt().toEpochMilli() - w.getStartedAt().toEpochMilli(),
                        w.getSequenceOrder() != null ? w.getSequenceOrder() : 0))
                .toList();
    }

    private AccountEntity accountForCurrentUser() {
        return accountRepository.findByUser_Id(SecurityUtils.currentUser().getId())
                .orElseThrow(() -> new IllegalStateException("Account not found"));
    }

    private Long requireAccountId(UserPrincipal principal) {
        return accountRepository.findByUser_Id(principal.getId())
                .map(AccountEntity::getId)
                .orElseThrow(() -> new IllegalStateException("Account not found"));
    }

    private AccountEntity findAccountForUpdate(Long accountId) {
        return accountRepository.findByIdForUpdate(accountId)
                .orElseThrow(() -> new IllegalStateException("Account not found"));
    }

    private WithdrawalEntity findWithdrawalForAccess(Long id) {
        UserPrincipal principal = SecurityUtils.currentUser();
        WithdrawalEntity entity = withdrawalRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Withdrawal not found"));
        if (principal.getRole() == Role.ADMIN) {
            return entity;
        }
        Long accountId = requireAccountId(principal);
        if (!entity.getAccountId().equals(accountId)) {
            throw new AccessDeniedException("Cannot access another user's withdrawal");
        }
        return entity;
    }

    private WithdrawalResult saveAndReturn(
            AccountEntity account,
            String customerName,
            BigDecimal amount,
            boolean success,
            String message,
            BigDecimal balanceAfter,
            String threadName,
            Instant startedAt,
            Integer sequenceOrder) {
        Instant finishedAt = Instant.now();
        WithdrawalEntity entity = new WithdrawalEntity(
                account, customerName, amount, success, message, balanceAfter, threadName,
                startedAt, finishedAt, sequenceOrder);
        withdrawalRepository.save(entity);
        return toResult(entity);
    }

    private AccountResponse toAccountResponse(AccountEntity account) {
        UserEntity user = userRepository.findById(account.getUserId())
                .orElseThrow(() -> new IllegalStateException("User not found"));
        return new AccountResponse(
                account.getId(),
                user.getId(),
                user.getUsername(),
                account.getBalance().doubleValue());
    }

    private WithdrawalResult toResult(WithdrawalEntity entity) {
        return new WithdrawalResult(
                entity.getId(),
                entity.getCustomerName(),
                entity.getAmount().doubleValue(),
                entity.isSuccess(),
                entity.getMessage(),
                entity.getBalanceAfter().doubleValue(),
                entity.getThreadName());
    }
}
