package com.bigdata.banking.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.bigdata.banking.dto.response.AdminStatsResponse;
import com.bigdata.banking.dto.request.AdminUserStatusRequest;

import com.bigdata.banking.dto.response.UserListResponse;

public interface AdminService {
    Page<UserListResponse> getUserList(String query, Pageable pageable);
    void unlockTransfer(long userId);
    void updateUserStatus(long userId, AdminUserStatusRequest request);
    AdminStatsResponse getStats();
}
