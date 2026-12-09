package com.bigdata.banking.dto.response;

public record UserResponse(
    String username,
    String fullname,
    String email,
    String phone 
){}
