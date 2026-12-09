package com.bigdata.banking.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController 
public class HealthCheck {
    
    private record InnerHealthCheck(String status) {
    }

    @GetMapping ("/health")
    public InnerHealthCheck healCheck(){
        return new InnerHealthCheck("OK");
    }
}
