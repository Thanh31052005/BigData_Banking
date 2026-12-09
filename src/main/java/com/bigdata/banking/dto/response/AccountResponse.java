package com.bigdata.banking.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AccountResponse(
    Long id,
    String accountNumber,
    BigDecimal balance,
    String status,
    String ownerFullName,
    String username,
    LocalDateTime createdAt
) {}

