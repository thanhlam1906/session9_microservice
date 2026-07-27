package com.pharmacy.service.controller;

import com.pharmacy.service.service.WarehouseService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class WarehouseController {

    private final WarehouseService warehouseService;

    public WarehouseController(WarehouseService warehouseService) {
        this.warehouseService = warehouseService;
    }

    @GetMapping("/warehouse/check/{medicineId}")
    public Map<String, Object> checkStock(@PathVariable String medicineId) {
        return warehouseService.checkStock(medicineId);
    }
}
