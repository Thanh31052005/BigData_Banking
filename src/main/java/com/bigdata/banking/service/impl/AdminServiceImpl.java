package com.bigdata.banking.service.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.bigdata.banking.dto.response.UserListResponse;
import com.bigdata.banking.repository.UserRepository;
import com.bigdata.banking.service.AdminService;

@Service 
public class AdminServiceImpl implements AdminService{
    
    private final UserRepository userRepository;

    AdminServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override 
    public Page<UserListResponse> getUserList(Pageable pageable){
       return userRepository.findAllUserList(pageable);
    }
}
