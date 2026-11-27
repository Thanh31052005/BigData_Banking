package com.example.banking.entity;
import java.time.LocalDateTime;

import org.springframework.security.core.userdetails.UserDetails;

import com.example.banking.enums.Role;
import com.example.banking.enums.UserStatus;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "users")
@Getter 
@Setter 
@NoArgsConstructor 
@AllArgsConstructor 
@Builder
public class UserEntity implements UserDetails{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column (unique = true, nullable = false)
    private String username;

    @Column (nullable = false)
    private String password;

    @Column(name = "full_name")
    private String fullName;

    @Column (unique = true)
    private String email;

    @Column (nullable = false)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role; // null default

    @Enumerated (EnumType.STRING)
    @Column (nullable = false)
    @Builder.Default
    private UserStatus status = UserStatus.ACTIVE; 

    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "transfer_pin")
    private String transferPin;
    
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private AccountEntity account;

    @Column(name = "pin_fail_count")
    @Builder.Default
    private int pinFailCount = 0;

    @Column(name = "transfer_locked")
    @Builder.Default
    private boolean transferLocked = false;


    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.role == null) {
            this.role = Role.USER;  // assign user role when create user
        }
    }
}