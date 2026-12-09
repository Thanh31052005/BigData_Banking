package com.bigdata.banking.dto.response;

public record AccountLookupResponse(
    String accountNumber,
    String fullName
){}
