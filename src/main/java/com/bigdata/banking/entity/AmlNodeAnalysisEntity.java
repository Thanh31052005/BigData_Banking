package com.bigdata.banking.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "aml_node_analysis")
@Getter
@Setter
@NoArgsConstructor
public class AmlNodeAnalysisEntity {
    @Id
    @Column(name = "account_id")
    private long accountId;

    @Column(name = "pagerank_score", nullable = false)
    private double pagerankScore;

    @Column(name = "in_degree", nullable = false)
    private int inDegree;

    @Column(name = "out_degree", nullable = false)
    private int outDegree;

    @Column(name = "total_received", nullable = false, precision = 19, scale = 2)
    private BigDecimal totalReceived = BigDecimal.ZERO;

    @Column(name = "total_sent", nullable = false, precision = 19, scale = 2)
    private BigDecimal totalSent = BigDecimal.ZERO;

    @Column(name = "risk_label", nullable = false, length = 32)
    private String riskLabel;

    @Column(name = "analyzed_at", nullable = false)
    private LocalDateTime analyzedAt;
}