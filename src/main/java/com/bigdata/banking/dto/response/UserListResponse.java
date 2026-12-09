package com.bigdata.banking.dto.response;

import java.time.LocalDateTime;
import java.math.BigDecimal;

import com.bigdata.banking.enums.Role;
import com.bigdata.banking.enums.UserStatus;

public record UserListResponse(
    long id,
    String username,
    String fullName,
    String email,
    String phone,
    Role role,
    UserStatus status,
    LocalDateTime createdAt,
    int pinFailCount,
    boolean transferLocked,
    Long accountId,
    String accountNumber,
    BigDecimal balance,
    UserStatus accountStatus
) {}
