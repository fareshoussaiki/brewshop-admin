package com.brewshop.admin.catalog.modifier.group;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
public class ModifierGroupCreationDTO {

    @NotBlank(message = "Group name is required")
    private String name;

    @NotNull(message = "Minimum selections required")
    @Min(value = 0, message = "Minimum selections cannot be negative")
    private Integer minSelections = 0;

    @NotNull(message = "Maximum selections required")
    @Min(value = 1, message = "Maximum selections must be at least 1")
    private Integer maxSelections = 1;

    // This captures the dynamic list of modifiers added inside the group
    @Valid
    @NotEmpty(message = "You must add at least one modifier to the group")
    private List<ModifierItemDTO> modifiers = new ArrayList<>();

    @Data
    public static class ModifierItemDTO {
        @NotBlank(message = "Modifier name is required")
        private String name;

        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.0", message = "Price cannot be negative")
        private BigDecimal price;
    }
}