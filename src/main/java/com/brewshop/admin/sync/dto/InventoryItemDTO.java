package com.brewshop.admin.sync.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
public class InventoryItemDTO {
    private UUID id;
    private String name;
    private String unitMeasurement;
    private BigDecimal currentStock;
    private BigDecimal lowStockAlert;
}