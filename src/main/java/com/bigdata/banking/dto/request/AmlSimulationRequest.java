package com.bigdata.banking.dto.request;

public record AmlSimulationRequest(Integer normalTxCount, Boolean includeLaunderingPatterns) {}