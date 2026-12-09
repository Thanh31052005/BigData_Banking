package com.bigdata.banking.dto.request;

import java.math.BigDecimal;

public record TransactionTransferRequest(
    String fromAccountNumber,
    String toAccountNumber,
    BigDecimal amount,
    String description,
    String transferPin
) {}
