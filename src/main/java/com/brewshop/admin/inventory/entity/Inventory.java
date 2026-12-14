package com.brewshop.admin.inventory.entity;

import com.brewshop.admin.core.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "inventory_items")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Inventory extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "branch_id", nullable = false)
    private String branchId;

    @Column(nullable = false)
    private String name;

    @Column(name = "current_stock", nullable = false)
    private BigDecimal currentStock;

    @Column(name = "unit_measurement", nullable = false)
    private String unitMeasurement;

    @Column(name = "low_stock_alert")
    private BigDecimal lowStockAlert;
}


