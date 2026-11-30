package com.bigdata.banking.controller.api.v1;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bigdata.banking.dto.response.UserListResponse;
import com.bigdata.banking.service.AdminService;

import lombok.RequiredArgsConstructor;
@RequiredArgsConstructor 
@RestController 
@RequestMapping ("/api/v1/admin")
public class AdminController {
    
    private final AdminService adminService;

    @GetMapping("/getUsers")
    public ResponseEntity<Page<UserListResponse>> getUser(
        @PageableDefault (page = 0, size = 10) Pageable pageable
    ) {
        return ResponseEntity.ok(adminService.getUserList(pageable));
    }
    
}
