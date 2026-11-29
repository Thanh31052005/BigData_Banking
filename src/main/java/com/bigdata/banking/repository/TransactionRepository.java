package com.bigdata.banking.repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.bigdata.banking.entity.TransactionEntity;

public interface TransactionRepository extends JpaRepository<TransactionEntity, Long> {

    @Query("SELECT t FROM TransactionEntity t " +
       "WHERE t.fromAccount.accountNumber = :accountNumber " +
       "OR t.toAccount.accountNumber = :accountNumber " +
       "ORDER BY t.createdAt DESC")
Page<TransactionEntity> findHistoryByAccountNumber(
        @Param("accountNumber") String accountNumber, 
        Pageable pageable
);

}