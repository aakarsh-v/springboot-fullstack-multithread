package com.atm;

public record AccountResponse(
        Long accountId,
        Long userId,
        String username,
        double balance
) {}
