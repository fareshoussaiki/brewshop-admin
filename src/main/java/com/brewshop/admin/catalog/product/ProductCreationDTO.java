package com.brewshop.admin.catalog.product;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
public class ProductCreationDTO {

    @NotBlank(message = "Product name is required")
    private String name;

    // Optional list of modifier groups (e.g., Milk Choice, Add Ons)
    private List<UUID> modifierGroupIds = new ArrayList<>();

    // The dynamic list of sizes added by the admin
    @Valid
    @NotEmpty(message = "At least one size variant must be added")
    private List<ProductVariantDTO> variants = new ArrayList<>();
}