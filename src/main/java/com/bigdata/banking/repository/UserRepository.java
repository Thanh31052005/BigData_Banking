package com.bigdata.banking.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bigdata.banking.entity.UserEntity;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findByUsername(String username);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    boolean existsByPhone(String phone);
    long countByTransferLockedTrue();

    @Query(value = """
        SELECT u FROM UserEntity u LEFT JOIN u.account a
        WHERE :query IS NULL OR :query = ''
            OR LOWER(u.username) LIKE LOWER(CONCAT('%', :query, '%'))
            OR LOWER(COALESCE(u.fullName, '')) LIKE LOWER(CONCAT('%', :query, '%'))
            OR LOWER(COALESCE(u.phone, '')) LIKE LOWER(CONCAT('%', :query, '%'))
            OR LOWER(COALESCE(a.accountNumber, '')) LIKE LOWER(CONCAT('%', :query, '%'))
        """,
        countQuery = """
        SELECT COUNT(u) FROM UserEntity u LEFT JOIN u.account a
        WHERE :query IS NULL OR :query = ''
            OR LOWER(u.username) LIKE LOWER(CONCAT('%', :query, '%'))
            OR LOWER(COALESCE(u.fullName, '')) LIKE LOWER(CONCAT('%', :query, '%'))
            OR LOWER(COALESCE(u.phone, '')) LIKE LOWER(CONCAT('%', :query, '%'))
            OR LOWER(COALESCE(a.accountNumber, '')) LIKE LOWER(CONCAT('%', :query, '%'))
        """)
    Page<UserEntity> searchUsers(@Param("query") String query, Pageable pageable);

}
