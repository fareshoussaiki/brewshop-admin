package com.brewshop.admin.catalog.modifier.group;

import com.brewshop.admin.catalog.modifier.ProductModifier;
import com.brewshop.admin.catalog.product.ProductMaster;
import com.brewshop.admin.core.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "modifier_groups")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ModifierGroup extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(name = "min_selections", nullable = false)
    private Integer minSelections = 0;

    @Column(name = "max_selections", nullable = false)
    private Integer maxSelections = 1;

    // A group has many modifiers inside it
    @OneToMany(mappedBy = "modifierGroup", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductModifier> modifiers = new ArrayList<>();

    // The products this group is attached to
    @ManyToMany(mappedBy = "modifierGroups")
    private Set<ProductMaster> products = new HashSet<>();
}