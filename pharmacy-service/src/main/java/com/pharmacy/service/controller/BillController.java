package com.pharmacy.service.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@RefreshScope
public class BillController {

    @Value("${pharmacy.vat-rate}")
    private double vatRate;

    @PostMapping("/bill")
    public Map<String, Object> calculateBill(@RequestBody Map<String, Object> request) {
        double totalMedicineCost = Double.parseDouble(request.get("totalMedicineCost").toString());
        double vatAmount = totalMedicineCost * vatRate;
        double finalTotal = totalMedicineCost + vatAmount;

        return Map.of(
                "totalMedicineCost", totalMedicineCost,
                "vatRate", vatRate,
                "vatAmount", Math.round(vatAmount * 100.0) / 100.0,
                "finalTotal", Math.round(finalTotal * 100.0) / 100.0,
                "message", "Bill calculated successfully"
        );
    }

    public double getVatRate() {
        return vatRate;
    }
}
