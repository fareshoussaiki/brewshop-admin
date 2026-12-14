package com.brewshop.admin.sync.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
public class OrderItemSyncDTO {
    @NotNull(message = "{id.required}")
    private UUID id;

    @NotNull(message = "{id.required}")
    private UUID productId;

    @NotBlank(message = "{product.name.required}")
    private String productName;

    @NotBlank(message = "{product.category.required}")
    private String productCategory;

    @NotNull(message = "{unit.price.required}")
    private BigDecimal unitPrice;

    @NotNull(message = "{quantity.required}")
    @Min(value = 1, message = "{quantity.min}")
    private Integer quantity;
}