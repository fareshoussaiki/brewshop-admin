package com.brewshop.admin.catalog.product;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class StatusUpdateDTO {
    @NotNull(message = "isActive is required")
    private Boolean isActive;
}