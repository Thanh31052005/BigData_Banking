package com.bigdata.banking.service;

import com.bigdata.banking.dto.response.AccountLookupResponse;
import com.bigdata.banking.dto.response.AccountResponse;

public interface AccountService {
    AccountResponse getMyAccount(String username);
    AccountLookupResponse getFullNameByAccountNumber(String accountNumber);
}
