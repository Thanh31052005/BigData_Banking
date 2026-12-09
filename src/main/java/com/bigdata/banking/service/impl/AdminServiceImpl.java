package com.bigdata.banking.service.impl;

import java.math.BigDecimal;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bigdata.banking.dto.request.AdminUserStatusRequest;
import com.bigdata.banking.dto.response.AdminStatsResponse;
import com.bigdata.banking.dto.response.UserListResponse;
import com.bigdata.banking.entity.UserEntity;
import com.bigdata.banking.enums.TransactionStatus;
import com.bigdata.banking.repository.AccountRepository;
import com.bigdata.banking.repository.AmlNodeAnalysisRepository;
import com.bigdata.banking.repository.TransactionRepository;
import com.bigdata.banking.repository.UserRepository;
import com.bigdata.banking.service.AdminService;

@Service 
public class AdminServiceImpl implements AdminService{
    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final AmlNodeAnalysisRepository amlNodeAnalysisRepository;
    private final TransactionRepository transactionRepository;

    AdminServiceImpl(UserRepository userRepository, AccountRepository accountRepository,
            AmlNodeAnalysisRepository amlNodeAnalysisRepository, TransactionRepository transactionRepository) {
        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
        this.amlNodeAnalysisRepository = amlNodeAnalysisRepository;
        this.transactionRepository = transactionRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserListResponse> getUserList(String query, Pageable pageable) {
        String normalized = query == null || query.isBlank() ? null : query.trim();
        return userRepository.searchUsers(normalized, pageable).map(user -> {
            var account = user.getAccount();
            return new UserListResponse(user.getId(), user.getUsername(), user.getFullName(), user.getEmail(),
                    user.getPhone(), user.getRole(), user.getStatus(), user.getCreatedAt(), user.getPinFailCount(),
                    user.isTransferLocked(), account == null ? null : account.getId(),
                    account == null ? null : account.getAccountNumber(), account == null ? null : account.getBalance(),
                    account == null ? null : account.getStatus());
        });
    }

    @Override
    @Transactional
    public void unlockTransfer(long userId) {
        UserEntity user = findUser(userId);
        user.setTransferLocked(false);
        user.setPinFailCount(0);
    }

    @Override
    @Transactional
    public void updateUserStatus(long userId, AdminUserStatusRequest request) {
        if (request == null || request.status() == null) {
            throw new IllegalArgumentException("Trạng thái phải là ACTIVE hoặc LOCKED");
        }
        UserEntity user = findUser(userId);
        user.setStatus(request.status());
        if (user.getAccount() != null) user.getAccount().setStatus(request.status());
    }

    @Override
    @Transactional(readOnly = true)
    public AdminStatsResponse getStats() {
        long completed = transactionRepository.countByStatus(TransactionStatus.COMPLETED)
            + transactionRepository.countByStatus(TransactionStatus.SUCCESS);
        BigDecimal volume = transactionRepository.sumAmountByStatus(TransactionStatus.COMPLETED)
            .add(transactionRepository.sumAmountByStatus(TransactionStatus.SUCCESS));
        return new AdminStatsResponse(userRepository.count(), accountRepository.count(), completed,
            volume,
            userRepository.countByTransferLockedTrue(), amlNodeAnalysisRepository.countByRiskLabelNot("NORMAL"));
    }

    private UserEntity findUser(long userId) {
        return userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy người dùng"));
    }
}
