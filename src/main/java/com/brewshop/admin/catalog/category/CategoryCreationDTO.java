package com.brewshop.admin.catalog.category;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CategoryCreationDTO {
    @NotBlank(message = "Category name is required")
    private String name;

    private String description;
}