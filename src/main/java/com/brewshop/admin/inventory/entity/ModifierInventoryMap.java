package com.brewshop.admin.inventory.entity;

import com.brewshop.admin.catalog.modifier.ProductModifier;
import com.brewshop.admin.core.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "modifier_inventory_map")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ModifierInventoryMap extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "modifier_id", nullable = false)
    private ProductModifier modifier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inventory_item_id", nullable = false)
    private Inventory inventoryItem;

    @Column(name = "quantity_consumed", nullable = false)
    private BigDecimal quantityConsumed;
}
