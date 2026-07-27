package com.pharmacy.service.controller;

import com.pharmacy.service.service.InsuranceService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/v1")
public class InsuranceController {

    private final InsuranceService insuranceService;

    public InsuranceController(InsuranceService insuranceService) {
        this.insuranceService = insuranceService;
    }

    @PostMapping("/insurance/validate")
    public CompletableFuture<Map<String, Object>> validateInsurance(@RequestBody Map<String, Object> request) {
        String cardId = request.get("insuranceCardId").toString();
        double totalCost = Double.parseDouble(request.get("totalCost").toString());
        return insuranceService.validateInsurance(cardId, totalCost);
    }
}
