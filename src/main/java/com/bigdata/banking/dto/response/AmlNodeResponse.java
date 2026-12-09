package com.bigdata.banking.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AmlNodeResponse(
        long accountId,
        String accountNumber,
        String fullName,
        String username,
        long userId,
        double pagerankScore,
        int inDegree,
        int outDegree,
        BigDecimal totalReceived,
        BigDecimal totalSent,
        String riskLabel,
        LocalDateTime analyzedAt) {}