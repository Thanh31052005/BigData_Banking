package com.bigdata.banking.dto.request;

public record RegisterRequest(
    String username,
    String password,
    String email,
    String fullName,
    String phone,
    String transferPin
) {}