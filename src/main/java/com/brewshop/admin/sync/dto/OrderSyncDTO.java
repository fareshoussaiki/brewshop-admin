package com.brewshop.admin.sync.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Validated
public class OrderSyncDTO {

    @NotNull(message = "{id.required}")
    private UUID id;

    @NotNull(message = "{subtotal.required}")
    @DecimalMin(value = "0.0", message = "{order.amount.min}")
    private BigDecimal subtotal;

    private BigDecimal taxAmount;

    @NotNull(message = "{totalAmount.required}")
    @DecimalMin(value = "0.0", message = "{order.amount.min}")
    private BigDecimal totalAmount;

    private String paymentStatus;
    private String voidReason;
    private LocalDateTime createdAt;
    @Valid
    private List<OrderItemSyncDTO> items;
}