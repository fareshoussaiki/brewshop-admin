package com.brewshop.admin.catalog.modifier.group;

import com.brewshop.admin.catalog.modifier.ProductModifier;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ModifierGroupServiceImpl implements ModifierGroupService {

    private final ModifierGroupRepository modifierGroupRepository;

    @Transactional(readOnly = true)
    public List<ModifierGroup> getAllGroups() {
        return modifierGroupRepository.findAllByOrderByNameAsc();
    }

    @Transactional
    public ModifierGroup createGroup(ModifierGroupCreationDTO dto) {
        // 1. Create the Parent Group
        ModifierGroup group = new ModifierGroup();
        group.setName(dto.getName());
        group.setMinSelections(dto.getMinSelections());
        group.setMaxSelections(dto.getMaxSelections());

        // 2. Map the child items and link them back to the parent
        List<ProductModifier> modifiers = dto.getModifiers().stream().map(itemDto -> {
            ProductModifier mod = new ProductModifier();
            mod.setName(itemDto.getName());
            mod.setPrice(itemDto.getPrice());
            mod.setModifierGroup(group); // Critical: establishes the foreign key
            return mod;
        }).collect(Collectors.toList());

        // 3. Attach children to parent
        group.setModifiers(modifiers);

        // 4. Save parent (Cascades to product_modifiers table automatically)
        return modifierGroupRepository.save(group);
    }
}