package com.brewshop.admin.inventory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class InventoryDTO {

    @NotBlank(message = "Item name is required")
    private String name;

    @NotBlank(message = "Unit of measurement is required (e.g., ml, g, units)")
    private String unitMeasurement;

    @NotNull(message = "Starting stock is required")
    @PositiveOrZero(message = "Stock cannot be negative")
    private BigDecimal currentStock;

    @NotNull(message = "Low stock alert threshold is required")
    @PositiveOrZero(message = "Threshold cannot be negative")
    private BigDecimal lowStockAlert;

    private String branchId;
}