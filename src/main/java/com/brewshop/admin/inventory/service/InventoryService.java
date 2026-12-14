package com.brewshop.admin.inventory.service;

import com.brewshop.admin.inventory.dto.InventoryDTO;
import com.brewshop.admin.inventory.entity.Inventory;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface InventoryService {
    List<Inventory> getAllInventory();
    Inventory getInventoryById(UUID id);
    Inventory createInventoryItem(InventoryDTO dto);
    Inventory updateInventoryItem(UUID id, InventoryDTO dto);

    // Crucial for when the delivery truck arrives or audits happen
    void adjustStockLevel(UUID id, BigDecimal adjustmentAmount, boolean isAbsoluteOverride);
}