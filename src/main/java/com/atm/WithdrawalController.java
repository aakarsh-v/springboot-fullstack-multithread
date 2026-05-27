package com.atm;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/withdrawals")
public class WithdrawalController {

    private final AccountService accountService;

    public WithdrawalController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping
    public List<WithdrawalResult> list(@RequestParam(required = false) Long accountId) {
        return accountService.listWithdrawals(accountId);
    }

    @GetMapping("/{id}")
    public WithdrawalResult get(@PathVariable Long id) {
        return accountService.getWithdrawal(id);
    }

    @PostMapping
    public WithdrawalResult create(@RequestBody WithdrawRequest request) {
        return accountService.createWithdrawal(request);
    }

    @PutMapping("/{id}")
    public WithdrawalResult update(@PathVariable Long id, @RequestBody WithdrawalUpdateRequest request) {
        return accountService.updateWithdrawal(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        accountService.deleteWithdrawal(id);
    }
}
