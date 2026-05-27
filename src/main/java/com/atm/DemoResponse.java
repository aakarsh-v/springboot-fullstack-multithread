package com.atm;

import java.util.List;

public record DemoResponse(
        double initialBalance,
        double finalBalance,
        List<WithdrawalResult> results,
        List<TimelineEvent> timeline,
        String lockStrategy
) {}
