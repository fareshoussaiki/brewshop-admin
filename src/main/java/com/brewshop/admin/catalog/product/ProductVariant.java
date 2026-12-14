package com.brewshop.admin.catalog.product;

import com.brewshop.admin.core.BaseEntity;
import com.brewshop.admin.inventory.ProductInventoryMap;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "product_variants")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductVariant extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // e.g., "Small", "Regular", "12oz"
    @Column(nullable = false, length = 50)
    private String size;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    // This allows you to 86 (deactivate) a specific size without killing the whole product
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;


    // The recipe for this specific size (e.g., deducts 200ml milk, 1 espresso shot)
    @OneToMany(mappedBy = "productVariant", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ProductInventoryMap> recipeItems = new ArrayList<>();


    // The link back to the parent product
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_master_id", nullable = false)
    private ProductMaster productMaster;
}