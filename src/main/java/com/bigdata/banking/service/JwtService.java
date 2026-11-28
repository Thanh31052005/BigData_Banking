package com.bigdata.banking.service;

import java.util.Map;

public interface JwtService {
    String generateToken(String username, String role);
    boolean isTokenValid(String token);
    String extractUsername(String token);
    String extractRole(String token);
    Map<String, Object> extractAllClaims(String token);
}
