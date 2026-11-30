package com.bigdata.banking.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.bigdata.banking.dto.response.UserListResponse;

@Service 
public interface AdminService {
    
    Page<UserListResponse> getUserList (Pageable pageable);
}
