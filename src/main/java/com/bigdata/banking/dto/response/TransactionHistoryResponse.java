package com.bigdata.banking.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.bigdata.banking.enums.TransactionStatus;

public record TransactionHistoryResponse(
        Long id,
        String direction, // "IN" (Tiền vào) hoặc "OUT" (Tiền ra)
        String fromAccountNumber,
        String toAccountNumber,
        BigDecimal amount,
        TransactionStatus status,
        LocalDateTime createdAt // Đổi tên/kiểu dữ liệu khớp với trường thời gian trong TransactionEntity
) {}
