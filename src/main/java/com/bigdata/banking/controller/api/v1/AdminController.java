package com.bigdata.banking.controller.api.v1;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bigdata.banking.dto.response.UserListResponse;
import com.bigdata.banking.dto.response.AdminStatsResponse;
import com.bigdata.banking.dto.request.AdminUserStatusRequest;
import com.bigdata.banking.service.AdminService;

import lombok.RequiredArgsConstructor;
@RequiredArgsConstructor 
@RestController 
@RequestMapping ("/api/v1/admin")
public class AdminController {
    
    private final AdminService adminService;

    @GetMapping({"/users", "/getUsers"})
    public ResponseEntity<Page<UserListResponse>> getUser(
        @RequestParam(required = false) String query,
        @PageableDefault (page = 0, size = 10) Pageable pageable
    ) {
        return ResponseEntity.ok(adminService.getUserList(query, pageable));
    }

    @PatchMapping("/users/{userId}/unlock-transfer")
    public ResponseEntity<Void> unlockTransfer(@PathVariable long userId) {
        adminService.unlockTransfer(userId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/users/{userId}/status")
    public ResponseEntity<Void> updateStatus(@PathVariable long userId, @RequestBody AdminUserStatusRequest request) {
        adminService.updateUserStatus(userId, request);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/stats")
    public ResponseEntity<AdminStatsResponse> getStats() {
        return ResponseEntity.ok(adminService.getStats());
    }
}
