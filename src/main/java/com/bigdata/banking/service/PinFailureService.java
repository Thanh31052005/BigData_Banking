package com.bigdata.banking.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.bigdata.banking.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PinFailureService {
    private final UserRepository userRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordFailure(long userId) {
        userRepository.findById(userId).ifPresent(user -> {
            int failures = user.getPinFailCount() + 1;
            user.setPinFailCount(failures);
            if (failures >= 3) user.setTransferLocked(true);
        });
    }
}