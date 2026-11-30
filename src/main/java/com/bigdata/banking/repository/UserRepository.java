package com.bigdata.banking.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.bigdata.banking.dto.response.UserListResponse;
import com.bigdata.banking.entity.UserEntity;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findByUsername(String username);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    boolean existsByPhone(String phone);

    @Query("""
        SELECT new com.bigdata.banking.dto.response.UserListResponse(
            u.username,
            u.fullName,
            u.email,
            u.phone,
            u.role,
            u.status,
            u.createdAt,
            u.transferLocked
        )
        FROM UserEntity u
    """)    Page<UserListResponse> findAllUserList(Pageable pageable);

}
