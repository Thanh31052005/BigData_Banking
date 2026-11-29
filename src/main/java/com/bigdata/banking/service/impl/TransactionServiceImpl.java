package com.bigdata.banking.service.impl;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bigdata.banking.dto.request.TransactionDepositRequest;
import com.bigdata.banking.dto.request.TransactionTransferRequest;
import com.bigdata.banking.dto.response.TransactionDepositResponse;
import com.bigdata.banking.dto.response.TransactionHistoryResponse;
import com.bigdata.banking.dto.response.TransactionTransferResponse;
import com.bigdata.banking.entity.AccountEntity;
import com.bigdata.banking.entity.TransactionEntity;
import com.bigdata.banking.enums.TransactionStatus;
import com.bigdata.banking.enums.TransactionType;
import com.bigdata.banking.repository.AccountRepository;
import com.bigdata.banking.repository.TransactionRepository;
import com.bigdata.banking.service.TransactionService;

@Service 
public class TransactionServiceImpl implements TransactionService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    TransactionServiceImpl(AccountRepository accountRepository, TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    @Override
    public TransactionDepositResponse deposit(TransactionDepositRequest req){
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        
        AccountEntity account = accountRepository.findByAccountNumber(req.accountNumber())
            .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản"));
        
            if(!account.getUser().getUsername().equals(currentUsername))
            throw new RuntimeException("Tài khoản hiện không phải của người sở hữu!");

        BigDecimal total = account.getBalance().add(req.amount());
        account.setBalance(total);
        AccountEntity savedAccount = accountRepository.save(account);
        String fullName = account.getUser().getFullName();
        return new TransactionDepositResponse(TransactionStatus.SUCCESS,fullName,req.amount());

    }

    @Override 
    @Transactional 
    public TransactionTransferResponse transfer(TransactionTransferRequest req){

        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();

        AccountEntity fromAccount = accountRepository.findByAccountNumber(req.fromAccountNumber())
            .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản chủ!"));
        AccountEntity toAccount = accountRepository.findByAccountNumber(req.toAccountNumber())
            .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản đích!"));

        if(!fromAccount.getUser().getUsername().equals(currentUsername))
            throw new RuntimeException("Bạn không có quyền thực thi giao dịch này!");
        //check valid parameters
        if(fromAccount.getAccountNumber().equals(req.toAccountNumber()))
            throw new RuntimeException("Không thể chuyển tiền cho chính mình!");
        if(fromAccount.getBalance().compareTo(req.amount()) < 0)
            throw new RuntimeException("Số dư không đủ!");
        if(req.amount() == null || req.amount().compareTo(BigDecimal.ZERO) < 0)
            throw new RuntimeException("Số tiền cần chuyển không hợp lệ!");

        fromAccount.setBalance(fromAccount.getBalance().subtract(req.amount()));
        toAccount.setBalance(toAccount.getBalance().add(req.amount()));

        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);

        String transferCode = UUID.randomUUID().toString();

        TransactionEntity transactionEntity = TransactionEntity.builder()
        .transactionCode(transferCode)
        .fromAccount(fromAccount)
        .toAccount(toAccount)
        .amount(req.amount())
        .type(TransactionType.TRANSFER)
        .status(TransactionStatus.SUCCESS)
        .description(req.description())
        .build();

        transactionRepository.save(transactionEntity);
        
        return new TransactionTransferResponse(
            TransactionStatus.SUCCESS,
            transferCode,
            LocalDateTime.now(),
            fromAccount.getAccountNumber(),
            toAccount.getAccountNumber(),
            req.amount(),
            req.description()
        );
    }

    @Override 
    public Page<TransactionHistoryResponse> getTransactionHistory (String username, Pageable pageablge){
        AccountEntity account = accountRepository.findByUserUsername(username)
            .orElseThrow(() -> new RuntimeException("Tài khoản hiện tại không hợp lệ!"));

        Page<TransactionEntity> transactionPage = transactionRepository.findHistoryByAccountNumber(account.getAccountNumber(), pageablge);

        return transactionPage.map(tx -> {
            String fromAcc = tx.getFromAccount() != null ? tx.getFromAccount().getAccountNumber() : null;
            String toAcc = tx.getToAccount() != null ? tx.getToAccount().getAccountNumber() : null;

            String direction = account.getAccountNumber().equals(toAcc) ? "IN" : "OUT";

            return new TransactionHistoryResponse(
                tx.getId(),
                direction,
                fromAcc,
                toAcc,
                tx.getAmount(),
                tx.getStatus(),
                tx.getCreatedAt()
            );
        }); 
    }
}
