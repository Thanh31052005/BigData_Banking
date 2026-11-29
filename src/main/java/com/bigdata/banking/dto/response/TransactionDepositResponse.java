package com.bigdata.banking.dto.response;

import java.math.BigDecimal;

import com.bigdata.banking.entity.AccountEntity;
import com.bigdata.banking.enums.TransactionStatus;

public record TransactionDepositResponse(
    TransactionStatus status,
    String ownerFullName,
    BigDecimal amount
) {}
