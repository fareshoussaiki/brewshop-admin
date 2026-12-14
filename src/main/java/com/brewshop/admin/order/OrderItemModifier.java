package com.brewshop.admin.order;

import com.brewshop.admin.core.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "order_item_modifiers")
@Getter
@Setter
public class OrderItemModifier extends BaseEntity {

    @Id
    private UUID id;

    // Links back to the specific drink (e.g., the Latte)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_item_id", nullable = false)
    private OrderItem orderItem;

    @Column(name = "modifier_id", nullable = false)
    private UUID modifierId;

    @Column(name = "modifier_name", nullable = false)
    private String modifierName;

    @Column(name = "extra_cost", nullable = false)
    private BigDecimal extraCost = BigDecimal.ZERO;
}