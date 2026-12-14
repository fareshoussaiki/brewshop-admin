package com.brewshop.admin.catalog.product;

import com.brewshop.admin.catalog.category.Category;
import com.brewshop.admin.catalog.category.CategoryRepository;
import com.brewshop.admin.catalog.modifier.group.ModifierGroup;
import com.brewshop.admin.catalog.modifier.group.ModifierGroupRepository;

import com.brewshop.admin.exception.DuplicateResourceException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductMasterRepository productMasterRepository;
    private final CategoryRepository categoryRepository;
    private final ModifierGroupRepository modifierGroupRepository;
    private final ProductVariantRepository productVariantRepository;

    private static final BigDecimal UAE_VAT_RATE = new BigDecimal("0.05");



    @Override
    @Transactional(readOnly = true)
    public List<ProductMaster> getAllProducts() {
        return productMasterRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductMaster> getProductsByCategory(UUID categoryId) {
        return productMasterRepository.findByCategoryId(categoryId);
    }

    @Override
    @Transactional
    public ProductMaster createProductForCategory(UUID categoryId, ProductCreationDTO dto) {
        if (productMasterRepository.existsByDisplayNameIgnoreCaseAndCategoryId(dto.getName(), categoryId)) {
            throw new DuplicateResourceException("A product named '" + dto.getName() + "' already exists in this category.");
        }

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));

        // 1. Create the Parent Master
        ProductMaster master = ProductMaster.builder()
                .displayName(dto.getName())
                .taxRate(UAE_VAT_RATE)
                .category(category)
                .syncStatus(SyncStatus.PENDING) // Explicitly mark as a draft
                .build();

        // 2. Link Modifier Groups
        if (dto.getModifierGroupIds() != null && !dto.getModifierGroupIds().isEmpty()) {
            List<ModifierGroup> selectedGroups = modifierGroupRepository.findAllById(dto.getModifierGroupIds());
            master.setModifierGroups(new HashSet<>(selectedGroups));
        }

        // 3. Loop through the variants from the UI and attach them to the Master
        if (dto.getVariants() != null) {
            for (ProductVariantDTO variantDTO : dto.getVariants()) {
                ProductVariant variant = ProductVariant.builder()
                        .size(variantDTO.getSize())
                        .price(variantDTO.getPrice())
                        .isActive(true)
                        .build();

                // Using the helper method ensures the bidirectional link is set!
                master.addVariant(variant);
            }
        }

        // 4. Save the Master (CascadeType.ALL saves the variants automatically!)
        return productMasterRepository.save(master);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductMaster getProductById(UUID id) {
        return productMasterRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + id));
    }

    @Override
    public ProductMaster updateProductStatus(ProductMaster product) {
        // Any change means it needs to be synced again
        product.setSyncStatus(SyncStatus.PENDING);
        return productMasterRepository.save(product);
    }

    @Override
    @Transactional(readOnly = true)
    public long getPendingSyncCount() {
        return productMasterRepository.countBySyncStatus(SyncStatus.PENDING);
    }

    @Override
    @Transactional
    public int publishPendingChanges() {
        List<ProductMaster> pendingMasters = productMasterRepository.findBySyncStatus(SyncStatus.PENDING);
        if (pendingMasters.isEmpty()) {
            return 0;
        }

        for (ProductMaster master : pendingMasters) {
            master.setSyncStatus(SyncStatus.SYNCED);
        }

        productMasterRepository.saveAll(pendingMasters);
        return pendingMasters.size();
    }

    @Override
    @Transactional
    public ProductVariant updateVariantStatus(UUID variantId, Boolean isActive) {
        ProductVariant variant = productVariantRepository.findById(variantId)
                .orElseThrow(() -> new IllegalArgumentException("Variant not found: " + variantId));

        variant.setIsActive(isActive);

        // Flag the parent master as PENDING so the change can be reviewed & published
        ProductMaster parent = variant.getProductMaster();
        parent.setSyncStatus(SyncStatus.PENDING);
        productMasterRepository.save(parent);

        return productVariantRepository.save(variant);
    }


    @Override
    @Transactional(readOnly = true)
    public ProductCreationDTO getProductForEdit(UUID productId) {
        ProductMaster master = getProductById(productId);
        if (master == null) throw new IllegalArgumentException("Product not found");

        ProductCreationDTO dto = new ProductCreationDTO();
        dto.setName(master.getDisplayName());

        // Extract the currently selected modifier groups
        List<UUID> groupIds = master.getModifierGroups().stream()
                .map(ModifierGroup::getId)
                .collect(Collectors.toList());
        dto.setModifierGroupIds(groupIds);

        // Extract the existing variants
        List<ProductVariantDTO> variantDTOs = master.getVariants().stream()
                .map(v -> {
                    ProductVariantDTO vDto = new ProductVariantDTO();
                    vDto.setSize(v.getSize());
                    vDto.setPrice(v.getPrice());
                    return vDto;
                })
                .collect(Collectors.toList());
        dto.setVariants(variantDTOs);

        return dto;
    }

    @Override
    @Transactional
    public void updateProductFamily(UUID productId, ProductCreationDTO dto) {

        ProductMaster master = getProductById(productId);
        UUID categoryId = master.getCategory().getId();

        if (productMasterRepository.existsByDisplayNameIgnoreCaseAndCategoryIdAndIdNot(dto.getName(), categoryId, productId)) {
            throw new DuplicateResourceException("Another product in this category is already using the name '" + dto.getName() + "'.");
        }
        
        master.setDisplayName(dto.getName());
        master.setSyncStatus(SyncStatus.PENDING);

        // 1. Update Modifiers safely
        master.getModifierGroups().clear();
        if (dto.getModifierGroupIds() != null && !dto.getModifierGroupIds().isEmpty()) {
            List<ModifierGroup> selectedGroups = modifierGroupRepository.findAllById(dto.getModifierGroupIds());
            master.getModifierGroups().addAll(selectedGroups);
        }

        // 2. Update Variants
        // Clearing the list triggers orphanRemoval=true, deleting old sizes automatically.
        // We then rebuild the list with the submitted form data.
        master.getVariants().clear();
        if (dto.getVariants() != null) {
            for (ProductVariantDTO variantDTO : dto.getVariants()) {
                ProductVariant variant = ProductVariant.builder()
                        .size(variantDTO.getSize())
                        .price(variantDTO.getPrice())
                        .isActive(true)
                        .build();
                master.addVariant(variant);
            }
        }

        productMasterRepository.save(master);
    }


    @Override
    @Transactional(readOnly = true)
    public long countProductsByCategory(UUID categoryId) {
        return productMasterRepository.countByCategoryId(categoryId);
    }

}