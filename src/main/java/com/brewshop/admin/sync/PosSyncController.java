package com.brewshop.admin.sync;

import com.brewshop.admin.sync.dto.InventoryItemDTO;
import com.brewshop.admin.sync.dto.ProductSyncDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/sync")
@RequiredArgsConstructor
public class PosSyncController {

    private final InventorySyncService inventorySyncService;
    private final CatalogSyncService catalogSyncService;


    @GetMapping("/inventory")
    public List<InventoryItemDTO> syncInventory() {
        return inventorySyncService.getInventoryForSync();
    }

    @GetMapping("/catalog")
    public ResponseEntity<List<ProductSyncDTO>> downloadCatalog() {
        List<ProductSyncDTO> catalog = catalogSyncService.getActiveCatalogForSync();
        return ResponseEntity.ok(catalog);
    }

}