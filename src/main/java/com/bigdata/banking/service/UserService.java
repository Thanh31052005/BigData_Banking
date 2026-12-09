package com.bigdata.banking.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bigdata.banking.dto.request.TransferPinRequest;
import com.bigdata.banking.dto.response.UserProfileResponse;
import com.bigdata.banking.entity.UserEntity;
import com.bigdata.banking.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public UserProfileResponse getProfile(String username) {
        UserEntity user = findUser(username);
        return new UserProfileResponse(user.getId(), user.getUsername(), user.getFullName(), user.getEmail(),
                user.getPhone(), user.getRole(), user.getStatus(), user.getCreatedAt(),
                user.getTransferPin() != null, user.getPinFailCount(), user.isTransferLocked());
    }

    @Transactional
    public void setTransferPin(String username, TransferPinRequest request) {
        String pin = request == null ? null : request.transferPin();
        if (pin == null || !pin.matches("\\d{4,6}")) {
            throw new IllegalArgumentException("Mã PIN phải gồm 4 đến 6 chữ số");
        }
        UserEntity user = findUser(username);
        if (user.isTransferLocked()) {
            throw new IllegalStateException("Chuyển khoản đang bị khóa; hãy liên hệ quản trị viên");
        }
        user.setTransferPin(passwordEncoder.encode(pin));
        user.setPinFailCount(0);
        user.setTransferLocked(false);
    }

    private UserEntity findUser(String username) {
        return userRepository.findByUsername(username).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy người dùng"));
    }
}