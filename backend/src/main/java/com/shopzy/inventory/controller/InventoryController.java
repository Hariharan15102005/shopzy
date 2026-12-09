package com.shopzy.inventory.controller;

import com.shopzy.common.dto.ApiResponse;
import com.shopzy.inventory.dto.InventoryDto;
import com.shopzy.inventory.service.InventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/inventory")
@Tag(name = "Inventory Availability", description = "Public live stock availability status for catalog products")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping("/product/{productId}")
    @Operation(summary = "Get live inventory availability and low-stock status for a product")
    public ApiResponse<InventoryDto> getProductInventory(@PathVariable Long productId) {
        return ApiResponse.ok("Inventory status retrieved", inventoryService.getInventoryByProductId(productId));
    }
}
