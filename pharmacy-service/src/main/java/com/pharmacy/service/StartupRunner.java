package com.pharmacy.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class StartupRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(StartupRunner.class);

    @Value("${app.branch-name}")
    private String branchName;

    @Value("${app.hotline}")
    private String hotline;

    @Value("${pharmacy.vat-rate}")
    private double vatRate;

    @Override
    public void run(String... args) {
        log.info("========================================");
        log.info("  Pharmacy Service - Khởi động thành công");
        log.info("  Chi nhánh: {}", branchName);
        log.info("  Hotline  : {}", hotline);
        log.info("  VAT Rate : {}%", vatRate * 100);
        log.info("========================================");
    }
}
