package com.brewshop.admin.sync;

import com.brewshop.admin.catalog.product.ProductVariant;
import com.brewshop.admin.catalog.product.ProductVariantRepository;
import com.brewshop.admin.core.TenantContext;
import com.brewshop.admin.inventory.entity.Inventory;
import com.brewshop.admin.catalog.product.ProductMasterRepository;
import com.brewshop.admin.order.OrderRepository;
import com.brewshop.admin.order.Order;
import com.brewshop.admin.order.OrderItem;
import com.brewshop.admin.order.PaymentStatus;
import com.brewshop.admin.sync.dto.OrderSyncDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderPullService {

    private final ProductMasterRepository productMasterRepository;
    private final OrderRepository orderRepository;
    private final ProductVariantRepository productVariantRepository;

    @Transactional
    public void processIncomingOrders(List<OrderSyncDTO> incomingOrders) { // <-- 2. Removed tenantId parameter

        // 3. Reach into the backpack to get our validated identities
        String currentTenantId = TenantContext.getCurrentTenant();
        String currentBranchId = TenantContext.getCurrentBranch();

        for (OrderSyncDTO orderDto : incomingOrders) {

            // Check if the order already exists in the Admin database
            Order existingOrder = orderRepository.findById(orderDto.getId()).orElse(null);

            if (existingOrder == null) {
                // BRAND NEW ORDER: Map the DTO to the Entity and save it
                Order newOrder = new Order();
                newOrder.setId(orderDto.getId());

                // 4. STAMP BOTH IDENTITIES ON THE RECEIPT
                newOrder.setTenantId(currentTenantId);
                newOrder.setBranchId(currentBranchId);

                newOrder.setSubtotal(orderDto.getSubtotal());
                newOrder.setTaxAmount(orderDto.getTaxAmount());
                newOrder.setTotalAmount(orderDto.getTotalAmount());
                newOrder.setPaymentStatus(PaymentStatus.valueOf(orderDto.getPaymentStatus()));
                newOrder.setVoidReason(orderDto.getVoidReason());

                // Map the items so they save to the database too
                if (orderDto.getItems() != null) {
                    orderDto.getItems().forEach(itemDto -> {
                        OrderItem item = new OrderItem();
                        item.setId(itemDto.getId());
                        item.setProductId(itemDto.getProductId());
                        item.setProductName(itemDto.getProductName());
                        item.setProductCategory(itemDto.getProductCategory());
                        item.setUnitPrice(itemDto.getUnitPrice());
                        item.setQuantity(itemDto.getQuantity());

                        // 5. STAMP BOTH IDENTITIES ON THE INDIVIDUAL ITEMS
                        item.setTenantId(currentTenantId);
                        item.setBranchId(currentBranchId);

                        newOrder.addItem(item);
                    });
                }

                orderRepository.save(newOrder);

                // Deduct inventory for new paid orders
                if ("PAID".equals(orderDto.getPaymentStatus())) {
                    processInventoryAdjustment(orderDto, false);
                }

            } else {
                // EXISTING ORDER: Check for state changes (like a Void)
                String oldStatus = existingOrder.getPaymentStatus().name();
                String newStatus = orderDto.getPaymentStatus();

                if ("PAID".equals(oldStatus) && "VOIDED".equals(newStatus)) {
                    // Update the order record so we know it was voided
                    existingOrder.setPaymentStatus(PaymentStatus.VOIDED);
                    orderRepository.save(existingOrder);

                    // Safely restock the inventory because we know it was previously PAID
                    processInventoryAdjustment(orderDto, true);
                }
            }
        }
    }


    private void processInventoryAdjustment(OrderSyncDTO orderDto, boolean isRestock) {
        orderDto.getItems().forEach(itemDto -> {

            // Find the specific size variant that was sold
            ProductVariant variant = productVariantRepository.findById(itemDto.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product variant not found"));

            // Deduct based on the specific size's recipe
            variant.getRecipeItems().forEach(recipeMap -> {
                Inventory inventory = recipeMap.getInventoryItem();

                BigDecimal adjustmentAmount = recipeMap.getQuantityConsumed()
                        .multiply(BigDecimal.valueOf(itemDto.getQuantity()));

                if (isRestock) {
                    inventory.setCurrentStock(inventory.getCurrentStock().add(adjustmentAmount));
                } else {
                    inventory.setCurrentStock(inventory.getCurrentStock().subtract(adjustmentAmount));
                }
            });
        });
    }
}