package com.brewshop.admin.sync.dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModifierDTO {

    private UUID id;
    private String name;
    private BigDecimal price;
}
