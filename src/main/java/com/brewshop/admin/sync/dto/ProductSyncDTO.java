package com.brewshop.admin.sync.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class ProductSyncDTO {
    private UUID id;
    private String name;
    private BigDecimal price;
    private String size;
    private String categoryName;
    private Boolean hasVariants;
    private Boolean isActive;
    private BigDecimal taxRate;
    private List<ModifierGroupSyncDTO> modifierGroups;
    private List<RecipeItemDTO> recipeItems;
}