package com.pharmacy.service.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Random;

@Service
public class WarehouseService {

    private static final Logger log = LoggerFactory.getLogger(WarehouseService.class);
    private final Random random = new Random();

    @CircuitBreaker(name = "warehouseCB", fallbackMethod = "checkWarehouseFallback")
    public Map<String, Object> checkStock(String medicineId) {
        // Mô phỏng gọi API kho tổng - đôi khi lỗi
        if (random.nextDouble() < 0.6) {
            log.error("Warehouse service call failed for medicine: {}", medicineId);
            throw new RuntimeException("Warehouse service unavailable");
        }

        return Map.of(
                "medicineId", medicineId,
                "warehouseStock", random.nextInt(100) + 10,
                "source", "WAREHOUSE"
        );
    }

    @SuppressWarnings("unused")
    private Map<String, Object> checkWarehouseFallback(String medicineId, Exception e) {
        log.warn("Circuit breaker fallback activated: {}", e.getMessage());
        return Map.of(
                "medicineId", medicineId,
                "localStock", random.nextInt(30) + 1,
                "source", "LOCAL_CACHE",
                "warning", "Không thể kết nối kho tổng. Hệ thống sẽ sử dụng dữ liệu tồn kho cục bộ để tiếp tục giao dịch"
        );
    }
}
