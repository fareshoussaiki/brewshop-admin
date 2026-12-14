package com.brewshop.admin.sync.dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecipeItemDTO {

    private UUID inventoryItemId;
    private String inventoryName;
    private BigDecimal quantityConsumed;
}
