package com.bigdata.banking.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bigdata.banking.entity.AmlNodeAnalysisEntity;

public interface AmlNodeAnalysisRepository extends JpaRepository<AmlNodeAnalysisEntity, Long> {
    List<AmlNodeAnalysisEntity> findAllByOrderByPagerankScoreDesc();
    long countByRiskLabelNot(String riskLabel);
}