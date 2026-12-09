package com.bigdata.banking.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.bigdata.banking.enums.UserStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity 
@Table (name = "account")
@Setter 
@Getter 
@AllArgsConstructor 
@NoArgsConstructor 
@Builder
public class AccountEntity {
    
    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private long id;

    @Column (name = "account_number", unique = true, nullable = false, length = 12)
    private String accountNumber;

    @Column (nullable = false, precision = 19, scale = 2)
    @Builder.Default
    private BigDecimal balance = BigDecimal.ZERO;

    @Enumerated (EnumType.STRING) 
    @Column (nullable = false)
    @Builder.Default
    private UserStatus status = UserStatus.ACTIVE;

    @OneToOne (fetch = FetchType.LAZY)
    @JoinColumn (name = "user_id", nullable = false, unique = true)
    private UserEntity user;

    @Column (name = "create_at", updatable = false)
    private LocalDateTime createAt;

    @Version
    private long version;

    @PrePersist
    protected void onCreate(){
        this.createAt = LocalDateTime.now();
    }
}
