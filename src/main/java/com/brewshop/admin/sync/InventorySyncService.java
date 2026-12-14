package com.brewshop.admin.sync;

import com.brewshop.admin.inventory.InventoryRepository;
import com.brewshop.admin.sync.dto.InventoryItemDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InventorySyncService {

    private final InventoryRepository inventoryItemRepository;

    @Transactional(readOnly = true)
    public List<InventoryItemDTO> getInventoryForSync() {
        return inventoryItemRepository.findAll()
                .stream()
                .map(item -> InventoryItemDTO.builder()
                        .id(item.getId())
                        .name(item.getName())
                        .unitMeasurement(item.getUnitMeasurement())
                        .currentStock(item.getCurrentStock())
                        .lowStockAlert(item.getLowStockAlert())
                        .build())
                .collect(Collectors.toList());
    }
}