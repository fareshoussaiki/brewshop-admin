package com.brewshop.admin.inventory.controller;

import com.brewshop.admin.inventory.dto.InventoryDTO;
import com.brewshop.admin.inventory.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping
    public String showStockLevels(Model model) {
        model.addAttribute("activeMenu", "inventory");
        model.addAttribute("inventoryItems", inventoryService.getAllInventory());
        model.addAttribute("inventoryForm", new InventoryDTO());
        return "inventory/stock-levels";
    }

    @PostMapping
    public String createInventoryItem(
            @Valid @ModelAttribute("inventoryForm") InventoryDTO dto,
            BindingResult bindingResult,
            Model model) {

        if (bindingResult.hasErrors()) {
            // If validation fails, reload the page with the error messages and the existing list
            model.addAttribute("inventoryItems", inventoryService.getAllInventory());
            return "inventory/stock-levels";
        }

        inventoryService.createInventoryItem(dto);
        return "redirect:/admin/inventory";
    }
}