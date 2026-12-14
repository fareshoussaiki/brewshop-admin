package com.brewshop.admin.inventory.service;

import com.brewshop.admin.inventory.InventoryRepository;
import com.brewshop.admin.inventory.dto.InventoryDTO;
import com.brewshop.admin.inventory.entity.Inventory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository inventoryRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Inventory> getAllInventory() {
        return inventoryRepository.findAll(); // Later, we can filter by branchId!
    }

    @Override
    @Transactional(readOnly = true)
    public Inventory getInventoryById(UUID id) {
        return inventoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Inventory item not found"));
    }

    @Override
    @Transactional
    public Inventory createInventoryItem(InventoryDTO dto) {
        Inventory item = new Inventory();
        item.setName(dto.getName());
        item.setUnitMeasurement(dto.getUnitMeasurement());
        item.setCurrentStock(dto.getCurrentStock());
        item.setLowStockAlert(dto.getLowStockAlert());

        // Hardcoded for now, but scalable for your future multi-branch vision
        item.setBranchId(dto.getBranchId() != null ? dto.getBranchId() : "demo-branch-1");

        return inventoryRepository.save(item);
    }

    @Override
    @Transactional
    public Inventory updateInventoryItem(UUID id, InventoryDTO dto) {
        Inventory item = getInventoryById(id);

        item.setName(dto.getName());
        item.setUnitMeasurement(dto.getUnitMeasurement());
        item.setLowStockAlert(dto.getLowStockAlert());
        // Note: We deliberately don't update currentStock here.
        // Stock should only be changed via transactions/adjustments, not generic edits!

        return inventoryRepository.save(item);
    }

    @Override
    @Transactional
    public void adjustStockLevel(UUID id, BigDecimal amount, boolean isAbsoluteOverride) {
        Inventory item = getInventoryById(id);

        if (isAbsoluteOverride) {
            // e.g., Manager counted the cups, there are exactly 480.
            item.setCurrentStock(amount);
        } else {
            // e.g., Truck delivered 500 cups. Current + 500.
            item.setCurrentStock(item.getCurrentStock().add(amount));
        }

        inventoryRepository.save(item);
    }
}