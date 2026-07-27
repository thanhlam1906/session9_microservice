package com.pharmacy.service.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.CompletableFuture;

@Service
public class InsuranceService {

    private static final Logger log = LoggerFactory.getLogger(InsuranceService.class);
    private final Random random = new Random();

    @CircuitBreaker(name = "insuranceCB", fallbackMethod = "insuranceFallback")
    @Retry(name = "insuranceRetry")
    @TimeLimiter(name = "insuranceTimeLimiter", fallbackMethod = "insuranceTimeoutFallback")
    public CompletableFuture<Map<String, Object>> validateInsurance(String insuranceCardId, double totalCost) {
        return CompletableFuture.supplyAsync(() -> {
            // Mô phỏng gọi API bảo hiểm - chậm, timeout, hoặc lỗi
            double randomValue = random.nextDouble();

            if (randomValue < 0.3) {
                // Mô phỏng timeout
                log.warn("Insurance validation timeout for card: {}", insuranceCardId);
                try {
                    Thread.sleep(5000); // 5s > 3s timeout
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }

            if (randomValue < 0.5) {
                // Mô phỏng lỗi kết nối
                log.error("Insurance service connection error for card: {}", insuranceCardId);
                throw new RuntimeException("Không thể kết nối đến máy chủ bảo hiểm");
            }

            // Thành công
            double discount = Math.round(totalCost * 0.2 * 100.0) / 100.0; // 20% discount
            log.info("Insurance validated for card: {}, discount: {}", insuranceCardId, discount);
            return Map.of(
                    "insuranceCardId", insuranceCardId,
                    "status", "VALIDATED",
                    "originalCost", totalCost,
                    "discount", discount,
                    "finalCost", Math.round((totalCost - discount) * 100.0) / 100.0,
                    "insuranceCoverage", "20%"
            );
        });
    }

    @SuppressWarnings("unused")
    private CompletableFuture<Map<String, Object>> insuranceTimeoutFallback(
            String insuranceCardId, double totalCost, Exception e) {
        return CompletableFuture.completedFuture(buildFallbackResult(insuranceCardId, totalCost, "TIMEOUT"));
    }

    @SuppressWarnings("unused")
    private CompletableFuture<Map<String, Object>> insuranceFallback(
            String insuranceCardId, double totalCost, Exception e) {
        log.warn("Insurance circuit breaker OPEN, using fallback for card: {}", insuranceCardId);
        return CompletableFuture.completedFuture(buildFallbackResult(insuranceCardId, totalCost, "CIRCUIT_OPEN"));
    }

    private Map<String, Object> buildFallbackResult(String cardId, double cost, String reason) {
        return Map.of(
                "insuranceCardId", cardId,
                "status", "PENDING_VERIFICATION",
                "originalCost", cost,
                "discount", 0.0,
                "finalCost", cost,
                "note", "Xác thực bảo hiểm sau — " + reason,
                "message", "Không thể xác thực bảo hiểm. Hệ thống tạm tính giá thuốc chưa chiết khấu. Vui lòng xác thực bảo hiểm sau."
        );
    }
}
