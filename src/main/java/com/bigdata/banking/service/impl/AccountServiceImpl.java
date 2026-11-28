package com.bigdata.banking.service.impl;

import com.bigdata.banking.dto.response.AccountResponse;
import com.bigdata.banking.entity.AccountEntity;
import com.bigdata.banking.repository.AccountRepository;
import com.bigdata.banking.service.AccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;

    @Override
    public AccountResponse getMyAccount(String username) {
        AccountEntity account = accountRepository.findByUserUsername(username)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản ngân hàng cho người dùng: " + username));

        return new AccountResponse(
                account.getId(),
                account.getAccountNumber(),
                account.getBalance(),
                account.getStatus().name(),
                account.getUser().getFullName(),
                account.getUser().getUsername(),
                account.getCreateAt()
        );
    }
}

