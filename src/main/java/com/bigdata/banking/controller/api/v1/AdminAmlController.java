package com.bigdata.banking.controller.api.v1;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.bigdata.banking.dto.request.AmlSimulationRequest;
import com.bigdata.banking.dto.response.AmlGraphResponse;
import com.bigdata.banking.dto.response.AmlNodeResponse;
import com.bigdata.banking.dto.response.AmlSimulationResponse;
import com.bigdata.banking.service.AmlService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/admin/aml")
@RequiredArgsConstructor
public class AdminAmlController {
    private final AmlService amlService;

    @PostMapping("/simulate")
    public ResponseEntity<AmlSimulationResponse> simulate(@RequestBody AmlSimulationRequest request) {
        return ResponseEntity.ok(amlService.simulate(request));
    }

    @PostMapping("/run-pagerank")
    public ResponseEntity<Integer> runPageRank() {
        return ResponseEntity.ok(amlService.runPageRank());
    }

    @GetMapping("/top-nodes")
    public ResponseEntity<List<AmlNodeResponse>> topNodes(@RequestParam(defaultValue = "20") int limit) {
        return ResponseEntity.ok(amlService.getTopNodes(limit));
    }

    @GetMapping("/graph")
    public ResponseEntity<AmlGraphResponse> graph(
            @RequestParam(defaultValue = "5") int topN,
            @RequestParam(defaultValue = "2") int depth) {
        return ResponseEntity.ok(amlService.getGraph(topN, depth));
    }
}