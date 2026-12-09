package com.bigdata.banking.service.impl;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bigdata.banking.dto.request.TransactionDepositRequest;
import com.bigdata.banking.dto.request.TransactionTransferRequest;
import com.bigdata.banking.dto.response.TransactionDepositResponse;
import com.bigdata.banking.dto.response.TransactionHistoryResponse;
import com.bigdata.banking.dto.response.TransactionTransferResponse;
import com.bigdata.banking.entity.AccountEntity;
import com.bigdata.banking.entity.TransactionEntity;
import com.bigdata.banking.entity.UserEntity;
import com.bigdata.banking.enums.TransactionStatus;
import com.bigdata.banking.enums.TransactionType;
import com.bigdata.banking.repository.AccountRepository;
import com.bigdata.banking.repository.TransactionRepository;
import com.bigdata.banking.repository.UserRepository;
import com.bigdata.banking.service.PinFailureService;
import com.bigdata.banking.service.TransactionService;

@Service 
public class TransactionServiceImpl implements TransactionService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final PinFailureService pinFailureService;

    TransactionServiceImpl(AccountRepository accountRepository, TransactionRepository transactionRepository,
            UserRepository userRepository, PasswordEncoder passwordEncoder, PinFailureService pinFailureService) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.pinFailureService = pinFailureService;
    }

    @Override
    @Transactional
    public TransactionDepositResponse deposit(TransactionDepositRequest req){
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        
        AccountEntity account = accountRepository.findByAccountNumber(req.accountNumber())
            .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản"));
        
        if(!account.getUser().getUsername().equals(currentUsername))
            throw new IllegalArgumentException("Tài khoản hiện không phải của người sở hữu!");
        if (account.getStatus() != com.bigdata.banking.enums.UserStatus.ACTIVE)
            throw new IllegalStateException("Tài khoản đang bị khóa");
        if (req.amount() == null || req.amount().compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("Số tiền nạp phải lớn hơn 0");

        BigDecimal total = account.getBalance().add(req.amount());
        account.setBalance(total);
        accountRepository.save(account);
        transactionRepository.save(TransactionEntity.builder().toAccount(account).amount(req.amount())
                .type(TransactionType.DEPOSIT).status(TransactionStatus.COMPLETED).description("Test deposit").build());
        String fullName = account.getUser().getFullName();
        return new TransactionDepositResponse(TransactionStatus.COMPLETED,fullName,req.amount());

    }

    @Override 
    @Transactional 
    public TransactionTransferResponse transfer(TransactionTransferRequest req){

        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();

        AccountEntity fromAccount = accountRepository.findByAccountNumber(req.fromAccountNumber())
            .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản chủ!"));
        AccountEntity toAccount = accountRepository.findByAccountNumber(req.toAccountNumber())
            .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản đích!"));

        if(!fromAccount.getUser().getUsername().equals(currentUsername))
            throw new IllegalArgumentException("Bạn không có quyền thực thi giao dịch này!");
        UserEntity sender = userRepository.findByUsername(currentUsername)
            .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy người dùng"));
        if (sender.getStatus() != com.bigdata.banking.enums.UserStatus.ACTIVE
            || fromAccount.getStatus() != com.bigdata.banking.enums.UserStatus.ACTIVE)
            throw new IllegalStateException("Tài khoản đang bị khóa");
        if (sender.isTransferLocked()) throw new IllegalStateException("Chuyển khoản đang bị khóa; hãy liên hệ quản trị viên");
        if (sender.getTransferPin() == null || req.transferPin() == null
            || !passwordEncoder.matches(req.transferPin(), sender.getTransferPin())) {
            pinFailureService.recordFailure(sender.getId());
            throw new IllegalArgumentException("Mã PIN chuyển khoản không chính xác");
        }
        sender.setPinFailCount(0);
        //check valid parameters
        if(fromAccount.getAccountNumber().equals(req.toAccountNumber()))
            throw new IllegalArgumentException("Không thể chuyển tiền cho chính mình!");
        if(req.amount() == null || req.amount().compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("Số tiền cần chuyển không hợp lệ!");
        if(fromAccount.getBalance().compareTo(req.amount()) < 0)
            throw new IllegalArgumentException("Số dư không đủ!");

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
        .status(TransactionStatus.COMPLETED)
        .description(req.description())
        .build();

        transactionRepository.save(transactionEntity);
        
        return new TransactionTransferResponse(
            TransactionStatus.COMPLETED,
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
            .orElseThrow(() -> new IllegalArgumentException("Tài khoản hiện tại không hợp lệ!"));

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
