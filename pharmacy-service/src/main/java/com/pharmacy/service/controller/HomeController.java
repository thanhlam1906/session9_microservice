package com.pharmacy.service.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RefreshScope
public class HomeController {

    @Value("${app.branch-name}")
    private String branchName;

    @Value("${app.hotline}")
    private String hotline;

    @GetMapping("/")
    public Map<String, String> home() {
        return Map.of(
                "branch", branchName,
                "hotline", hotline,
                "message", "Pharmacy Service is running"
        );
    }
}
