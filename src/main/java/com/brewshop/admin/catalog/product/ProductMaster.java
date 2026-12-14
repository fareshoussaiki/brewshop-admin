package com.brewshop.admin.catalog.product;

import com.brewshop.admin.catalog.category.Category;
import com.brewshop.admin.catalog.modifier.group.ModifierGroup;
import com.brewshop.admin.core.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "product_master", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"category_id", "display_name"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductMaster extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "display_name", nullable = false, length = 100)
    private String displayName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(name = "tax_rate", nullable = false, precision = 4, scale = 2)
    @Builder.Default
    private BigDecimal taxRate = new BigDecimal("0.05");

    // The master switch to disable the entire product family (e.g., all Espresso sizes)
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    // The modifiers attached to this master apply to all its size variants
    @ManyToMany
    @JoinTable(
            name = "product_master_modifier_group_links",
            joinColumns = @JoinColumn(name = "product_master_id"),
            inverseJoinColumns = @JoinColumn(name = "group_id")
    )
    @Builder.Default
    private Set<ModifierGroup> modifierGroups = new HashSet<>();

    // The child variants (Small, Medium, Large)
    @OneToMany(mappedBy = "productMaster", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ProductVariant> variants = new ArrayList<>();

    // The new Draft/Sync mechanism
    @Enumerated(EnumType.STRING)
    @Column(name = "sync_status", nullable = false)
    @Builder.Default
    private SyncStatus syncStatus = SyncStatus.PENDING;

    // Helper method to keep both sides of the bidirectional relationship in sync
    public void addVariant(ProductVariant variant) {
        variants.add(variant);
        variant.setProductMaster(this);
    }
}