package com.bigdata.banking.controller.api.v1;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bigdata.banking.dto.request.TransferPinRequest;
import com.bigdata.banking.dto.response.UserProfileResponse;
import com.bigdata.banking.service.UserService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<UserProfileResponse> getMe(Authentication authentication) {
        return ResponseEntity.ok(userService.getProfile(authentication.getName()));
    }

    @PostMapping("/transfer-pin")
    public ResponseEntity<Void> setTransferPin(Authentication authentication, @RequestBody TransferPinRequest request) {
        userService.setTransferPin(authentication.getName(), request);
        return ResponseEntity.noContent().build();
    }
}
