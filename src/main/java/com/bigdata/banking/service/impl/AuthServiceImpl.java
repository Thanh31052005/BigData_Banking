package com.bigdata.banking.service.impl;

import java.math.BigDecimal;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bigdata.banking.dto.request.LoginRequest;
import com.bigdata.banking.dto.request.RegisterRequest;
import com.bigdata.banking.dto.response.AuthResponse;
import com.bigdata.banking.entity.AccountEntity;
import com.bigdata.banking.entity.UserEntity;
import com.bigdata.banking.enums.Role;
import com.bigdata.banking.enums.UserStatus;
import com.bigdata.banking.repository.AccountRepository;
import com.bigdata.banking.repository.UserRepository;
import com.bigdata.banking.service.AuthService;
import com.bigdata.banking.service.JwtService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new RuntimeException("Username đã tồn tại!");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new RuntimeException("Email đã được sử dụng!");
        }
        if (userRepository.existsByPhone(request.phone())) {
            throw new RuntimeException("Số điện thoại đã được sử dụng!");
        }

        // Tạo User khớp đầy đủ các cột trong bảng users
        UserEntity user = UserEntity.builder()
                .username(request.username())
                .password(passwordEncoder.encode(request.password()))
                .email(request.email())
                .fullName(request.fullName())
                .phone(request.phone())
                .transferPin(passwordEncoder.encode(request.transferPin()))
                .role(Role.USER)
                .status(UserStatus.ACTIVE)
                .pinFailCount(0)
                .transferLocked(false)
                .build();

        UserEntity savedUser = userRepository.save(user);

        // Tạo Account khớp với bảng account (account_number 12 số)
        AccountEntity account = AccountEntity.builder()
                .user(savedUser)
                .accountNumber(generateUniqueAccountNumber())
                .balance(BigDecimal.ZERO)
                .status(UserStatus.ACTIVE) // Hoặc AccountStatus.ACTIVE tùy enum trong Entity của bạn
                .build();

        accountRepository.save(account);

        String token = jwtService.generateToken(savedUser.getUsername(), savedUser.getRole().name());
        return new AuthResponse(token, savedUser.getUsername(), savedUser.getRole().name());
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        UserEntity user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new RuntimeException("Tài khoản hoặc mật khẩu không chính xác!"));

        if (user.getStatus() == UserStatus.LOCKED) {
            throw new RuntimeException("Tài khoản của bạn đã bị khóa!");
        }

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new RuntimeException("Tài khoản hoặc mật khẩu không chính xác!");
        }

        String token = jwtService.generateToken(user.getUsername(), user.getRole().name());

        return new AuthResponse(token, user.getUsername(), user.getRole().name());
    }

    private String generateUniqueAccountNumber() {
        String accountNumber;
        do {
            long randomNum = ThreadLocalRandom.current().nextLong(1_000_000_000L, 10_000_000_000L);
            accountNumber = String.valueOf(randomNum);
        } while (accountRepository.existsByAccountNumber(accountNumber));
        return accountNumber;
    }
}
