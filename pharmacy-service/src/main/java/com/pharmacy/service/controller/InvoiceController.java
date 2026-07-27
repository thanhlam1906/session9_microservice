package com.pharmacy.service.controller;

import com.pharmacy.service.service.InvoiceService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class InvoiceController {

    private final InvoiceService invoiceService;

    public InvoiceController(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    @PostMapping("/invoice/export")
    public Map<String, Object> exportInvoice(@RequestBody Map<String, Object> invoiceData) {
        return invoiceService.exportInvoice(invoiceData);
    }
}
