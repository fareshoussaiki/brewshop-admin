package com.brewshop.admin.sync.dto;

import lombok.*;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModifierGroupSyncDTO {

    private UUID id;
    private String name;
    private Integer minSelections;
    private Integer maxSelections;
    private List<ModifierDTO> modifiers;
}