package com.bigdata.banking.dto.response;

import java.time.LocalDateTime;

import com.bigdata.banking.enums.Role;
import com.bigdata.banking.enums.UserStatus;

public record UserListResponse(
    String username,
    String fullName,
    String email,
    String phone,
    Role role,
    UserStatus status,
    LocalDateTime createdAt,
    boolean transferLocked
) {}
