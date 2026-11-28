package com.bigdata.banking.dto.request;

public record UserRequest(String username, String password, String fullname, String email, String phone) {
}