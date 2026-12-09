package com.bigdata.banking.dto.request;

import com.bigdata.banking.enums.UserStatus;

public record AdminUserStatusRequest(UserStatus status) {}