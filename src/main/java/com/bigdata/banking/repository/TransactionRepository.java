package com.bigdata.banking.repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.bigdata.banking.entity.TransactionEntity;
import com.bigdata.banking.enums.TransactionStatus;
import java.math.BigDecimal;

public interface TransactionRepository extends JpaRepository<TransactionEntity, Long> {

    @Query("SELECT t FROM TransactionEntity t " +
       "WHERE t.fromAccount.accountNumber = :accountNumber " +
       "OR t.toAccount.accountNumber = :accountNumber " +
       "ORDER BY t.createdAt DESC")
Page<TransactionEntity> findHistoryByAccountNumber(
        @Param("accountNumber") String accountNumber, 
        Pageable pageable
);

long countByStatus(TransactionStatus status);

@Query("SELECT COALESCE(SUM(t.amount), 0) FROM TransactionEntity t WHERE t.status = :status")
BigDecimal sumAmountByStatus(@Param("status") TransactionStatus status);

@Query("SELECT t FROM TransactionEntity t WHERE t.status IN (:completedStatus, :legacySuccess) AND t.fromAccount IS NOT NULL AND t.toAccount IS NOT NULL")
java.util.List<TransactionEntity> findGraphTransactions(
        @Param("completedStatus") TransactionStatus completedStatus,
        @Param("legacySuccess") TransactionStatus legacySuccess);

}