package com.pharmacy.service.service;

import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

@Service
public class InvoiceService {

    private static final Logger log = LoggerFactory.getLogger(InvoiceService.class);
    private final Random random = new Random();

    @RateLimiter(name = "invoiceRateLimiter", fallbackMethod = "invoiceRateLimitFallback")
    @Retry(name = "invoiceRetry", fallbackMethod = "invoiceRetryFallback")
    public Map<String, Object> exportInvoice(Map<String, Object> invoiceData) {
        String invoiceId = UUID.randomUUID().toString().substring(0, 8);

        // Mô phỏng lỗi mạng tạm thời
        if (random.nextDouble() < 0.4) {
            log.error("Network error while exporting invoice");
            throw new RuntimeException("Lỗi kết nối mạng khi xuất hóa đơn");
        }

        log.info("Invoice {} exported successfully", invoiceId);
        return Map.of(
                "invoiceId", invoiceId,
                "status", "EXPORTED",
                "timestamp", LocalDateTime.now().toString(),
                "data", invoiceData
        );
    }

    @SuppressWarnings("unused")
    private Map<String, Object> invoiceRetryFallback(Map<String, Object> invoiceData, Exception e) {
        log.error("Retry exhausted for invoice export: {}", e.getMessage());
        return Map.of(
                "invoiceId", UUID.randomUUID().toString().substring(0, 8),
                "status", "PENDING_RETRY",
                "message", "Không thể xuất hóa đơn sau 3 lần thử. Hóa đơn đã được lưu tạm, sẽ tự động gửi lại sau.",
                "error", e.getMessage()
        );
    }

    @SuppressWarnings("unused")
    private Map<String, Object> invoiceRateLimitFallback(Map<String, Object> invoiceData, Exception e) {
        log.warn("Rate limit exceeded for invoice export");
        return Map.of(
                "status", "RATE_LIMITED",
                "message", "Quá số lượng hóa đơn cho phép (tối đa 5 hóa đơn/10 giây). Vui lòng thử lại sau.",
                "retryAfterSeconds", 10
        );
    }
}
