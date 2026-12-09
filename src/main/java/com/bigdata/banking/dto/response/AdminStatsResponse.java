package com.bigdata.banking.dto.response;

import java.math.BigDecimal;

public record AdminStatsResponse(
        long totalUsers,
        long totalAccounts,
        long completedTransactions,
        BigDecimal totalVolume,
        long transferLockedUsers,
        long suspiciousNodes) {}