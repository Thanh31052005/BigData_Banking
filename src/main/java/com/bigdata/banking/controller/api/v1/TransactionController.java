package com.bigdata.banking.controller.api.v1;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bigdata.banking.dto.request.TransactionDepositRequest;
import com.bigdata.banking.dto.request.TransactionTransferRequest;
import com.bigdata.banking.dto.response.TransactionDepositResponse;
import com.bigdata.banking.dto.response.TransactionTransferResponse;
import com.bigdata.banking.service.TransactionService;

import lombok.RequiredArgsConstructor;

@RestController 
@RequestMapping ("/api/v1/transaction")
@RequiredArgsConstructor 
public class TransactionController {
    
    private final TransactionService transactionService;

    @PostMapping("/deposit")
    public ResponseEntity<TransactionDepositResponse> deposit(@RequestBody TransactionDepositRequest req) {
        TransactionDepositResponse response = transactionService.deposit(req);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
    
    @PostMapping("/transfer")
    public ResponseEntity<TransactionTransferResponse> transfer(@RequestBody TransactionTransferRequest req) {
        TransactionTransferResponse response = transactionService.transfer(req);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
