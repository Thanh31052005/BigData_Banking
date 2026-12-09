package com.bigdata.banking.controller.api.v1;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.bigdata.banking.dto.response.AccountLookupResponse;
import com.bigdata.banking.dto.response.AccountResponse;
import com.bigdata.banking.service.AccountService;

import lombok.RequiredArgsConstructor;


@RestController
@RequestMapping("/api/v1/account")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @GetMapping("/me")
    public ResponseEntity<AccountResponse> getMyAccount(Authentication authentication) {
        String username = authentication.getName();
        AccountResponse response = accountService.getMyAccount(username);
        return response == null ? ResponseEntity.noContent().build() : ResponseEntity.ok(response);
    }

    @GetMapping("/lookup")
    public ResponseEntity<AccountLookupResponse> getFullNameByAccountNumber(@RequestParam String accountNumber){
        return ResponseEntity.status(HttpStatus.OK).body(accountService.getFullNameByAccountNumber(accountNumber));
    }
    
}