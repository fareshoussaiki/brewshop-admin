package com.brewshop.admin.sync;

import com.brewshop.admin.catalog.product.ProductMasterRepository;
import com.brewshop.admin.catalog.product.SyncStatus;
import com.brewshop.admin.sync.dto.ModifierDTO;
import com.brewshop.admin.sync.dto.ModifierGroupSyncDTO;
import com.brewshop.admin.sync.dto.ProductSyncDTO;
import com.brewshop.admin.sync.dto.RecipeItemDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CatalogSyncService {

    private final ProductMasterRepository productMasterRepository;

    public List<ProductSyncDTO> getActiveCatalogForSync() {
        // CHANGED: Only return products that have been published (SYNCED)
        return productMasterRepository.findBySyncStatus(SyncStatus.SYNCED)
                .stream()
                .flatMap(master -> master.getVariants().stream().map(variant -> {

                    List<ModifierGroupSyncDTO> mappedGroups = master.getModifierGroups().stream()
                            .map(group -> ModifierGroupSyncDTO.builder()
                                    .id(group.getId())
                                    .name(group.getName())
                                    .minSelections(group.getMinSelections())
                                    .maxSelections(group.getMaxSelections())
                                    .modifiers(group.getModifiers().stream()
                                            .map(modifier -> ModifierDTO.builder()
                                                    .id(modifier.getId())
                                                    .name(modifier.getName())
                                                    .price(modifier.getPrice())
                                                    .build())
                                            .collect(Collectors.toList()))
                                    .build())
                            .toList();

                    List<RecipeItemDTO> mappedRecipes = variant.getRecipeItems().stream()
                            .map(recipeMap -> RecipeItemDTO.builder()
                                    .inventoryItemId(recipeMap.getInventoryItem().getId())
                                    .inventoryName(recipeMap.getInventoryItem().getName())
                                    .quantityConsumed(recipeMap.getQuantityConsumed())
                                    .build())
                            .collect(Collectors.toList());

                    return ProductSyncDTO.builder()
                            .id(variant.getId())
                            .name(master.getDisplayName())
                            .size(variant.getSize())
                            .price(variant.getPrice())
                            .categoryName(master.getCategory().getName())
                            .hasVariants(master.getVariants().size() > 1)
                            .isActive(master.getIsActive() && variant.getIsActive())
                            .taxRate(master.getTaxRate())
                            .modifierGroups(mappedGroups)
                            .recipeItems(mappedRecipes)
                            .build();
                }))
                .collect(Collectors.toList());
    }
}