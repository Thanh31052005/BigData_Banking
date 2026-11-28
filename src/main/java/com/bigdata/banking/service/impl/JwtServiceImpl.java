package com.bigdata.banking.service.impl;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.bigdata.banking.service.JwtService;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

@Service 
public class JwtServiceImpl implements JwtService {
    @Value ("${jwt.secret}")
    private String secretKey;

    @Value ("${jwt.ttl}")
    private long expirationMs;


    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override 
    public String generateToken(String username, String role){
        try{
            Map<String, Object> header = Map.of(
                "alg", "HS256",
                "typ", "JWT"
            );


            long now = System.currentTimeMillis();
            Map<String, Object> payload = new HashMap<>();

            payload.put("sub", username);
            payload.put("role", role);
            payload.put("iat", now);
            payload.put("exp", now + expirationMs);

            String encodedHeader = base64UrlEncode(objectMapper.writeValueAsBytes(header));
            String encodedPayload = base64UrlEncode(objectMapper.writeValueAsBytes(payload));

            String dataToSign = encodedHeader + "." + encodedPayload;
            String signature = hmacSha256(dataToSign, secretKey);

            return dataToSign + "." + signature;

        } catch(Exception e){
            throw new RuntimeException("Lỗi tạo JWT token: ",e);
        }
    }
    @Override
    public boolean isTokenValid(String token){

        try{
            String[] parts = token.split("\\.");
            if (parts.length != 3) return false;

            String encodedHeader = parts[0];
            String encodedPayload = parts[1];
            String providedSignature = parts[2];

            String expectedSignature = hmacSha256(encodedHeader + "." + encodedPayload, secretKey);

            boolean isSignatureMatch = MessageDigest.isEqual(
                providedSignature.getBytes(StandardCharsets.UTF_8), 
                expectedSignature.getBytes(StandardCharsets.UTF_8)
            );
            if (!isSignatureMatch) return false;

            Map<String, Object> payload = extractAllClaims(token);
            long exp = ((Number) payload.get("exp")).longValue();

            return System.currentTimeMillis() < exp;

        }catch(Exception e ){
            return false;
        }
    }

    @Override
    public String extractUsername(String token){
        Map<String, Object> claims = extractAllClaims(token);
        return (String) claims.get("sub");
    }

    @Override
    public Map<String, Object> extractAllClaims(String token){
        try{
            String[] parts = token.split("\\.");
            byte[] decodedBytes = Base64.getUrlDecoder().decode(parts[1]);
            return objectMapper.readValue(decodedBytes, new TypeReference<> () {});
        }catch(Exception e){
            throw new RuntimeException("Không thể giải mã payload của JWT: ", e);
        }
    }

    private String base64UrlEncode(byte[] bytes){
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hmacSha256(String data, String secret) throws Exception{
        Mac mac = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKeySpec = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        mac.init(secretKeySpec);
        byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        return base64UrlEncode(hash);
    }

}
