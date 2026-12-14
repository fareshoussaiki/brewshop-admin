package com.brewshop.admin.catalog.modifier;

import com.brewshop.admin.catalog.modifier.group.ModifierGroup;
import com.brewshop.admin.core.BaseEntity;
import com.brewshop.admin.inventory.entity.ModifierInventoryMap;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "product_modifiers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductModifier extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "group_id", nullable = false)
    private ModifierGroup modifierGroup;

    @OneToMany(mappedBy = "modifier", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ModifierInventoryMap> recipeItems = new ArrayList<>();
}