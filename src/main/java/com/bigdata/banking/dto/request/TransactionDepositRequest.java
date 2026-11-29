package com.bigdata.banking.dto.request;

import java.math.BigDecimal;

public record TransactionDepositRequest(
    BigDecimal amount,
    String accountNumber
) {}
