package com.bigdata.banking.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record AmlGraphResponse(List<AmlNodeResponse> nodes, List<Edge> edges) {
    public record Edge(long source, long target, BigDecimal amount, long transactionCount) {}
}