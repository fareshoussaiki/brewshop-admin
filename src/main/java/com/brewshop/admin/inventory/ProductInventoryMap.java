package com.brewshop.admin.inventory;

import com.brewshop.admin.catalog.product.ProductVariant;
import com.brewshop.admin.core.BaseEntity;
import com.brewshop.admin.inventory.entity.Inventory;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "product_inventory_map")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ProductInventoryMap extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "variant_id", nullable = false)
    private ProductVariant productVariant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inventory_item_id", nullable = false)
    private Inventory inventoryItem;

    // How much to deduct (e.g., 1 cup, 2 shots, 300 ml)
    @Column(name = "quantity_consumed", nullable = false)
    private BigDecimal quantityConsumed;
}
