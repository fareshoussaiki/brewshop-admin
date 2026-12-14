package com.brewshop.admin.sync;

import com.brewshop.admin.sync.dto.OrderSyncDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/sync/orders")
@RequiredArgsConstructor
@Validated
public class OrderSyncController {

    private final OrderPullService orderPullService;

    @PostMapping
    public ResponseEntity<Void> receiveOrders(@Valid @RequestBody List<OrderSyncDTO> orders) {
        orderPullService.processIncomingOrders(orders);
        return ResponseEntity.ok().build();
    }
}