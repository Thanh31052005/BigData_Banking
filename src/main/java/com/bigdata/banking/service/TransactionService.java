package com.bigdata.banking.service;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import com.bigdata.banking.dto.request.TransactionDepositRequest;
import com.bigdata.banking.dto.request.TransactionTransferRequest;
import com.bigdata.banking.dto.response.TransactionDepositResponse;
import com.bigdata.banking.dto.response.TransactionHistoryResponse;
import com.bigdata.banking.dto.response.TransactionTransferResponse;

@Service 
public interface TransactionService {
    TransactionDepositResponse deposit(TransactionDepositRequest req);
    TransactionTransferResponse transfer(TransactionTransferRequest req);
    Page<TransactionHistoryResponse> getTransactionHistory(String username, Pageable pageable);
}
