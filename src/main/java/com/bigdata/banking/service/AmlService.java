package com.bigdata.banking.service;

import java.util.List;

import com.bigdata.banking.dto.request.AmlSimulationRequest;
import com.bigdata.banking.dto.response.AmlGraphResponse;
import com.bigdata.banking.dto.response.AmlNodeResponse;
import com.bigdata.banking.dto.response.AmlSimulationResponse;

public interface AmlService {
    AmlSimulationResponse simulate(AmlSimulationRequest request);
    int runPageRank();
    List<AmlNodeResponse> getTopNodes(int limit);
    AmlGraphResponse getGraph(int topN, int depth);
}