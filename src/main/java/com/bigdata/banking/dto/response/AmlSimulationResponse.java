package com.bigdata.banking.dto.response;

public record AmlSimulationResponse(int generatedTransactions, int generatedAccounts, String message) {}