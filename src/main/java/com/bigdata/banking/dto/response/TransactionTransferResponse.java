package com.bigdata.banking.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.bigdata.banking.enums.TransactionStatus;

public record TransactionTransferResponse(
    TransactionStatus status,
    String transactionCode,
    LocalDateTime createAt,
    String fromAccount,
    String toAccount,
    BigDecimal amount,
   String description
){}
