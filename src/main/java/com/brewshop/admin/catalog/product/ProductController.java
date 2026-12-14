package com.brewshop.admin.catalog.product;

import com.brewshop.admin.catalog.category.Category;
import com.brewshop.admin.catalog.category.CategoryService;
import com.brewshop.admin.catalog.modifier.group.ModifierGroupService;
import com.brewshop.admin.exception.DuplicateResourceException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Controller
@RequestMapping("/admin/products") // CHANGED: Global mapping
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final ModifierGroupService modifierGroupService;

    @GetMapping
    public String viewProducts(@RequestParam(required = false) UUID categoryId, Model model) {
        model.addAttribute("activeMenu", "products");

        // Pass all categories so the view can build the top filter tabs
        List<Category> allCategories = categoryService.getAllCategories();
        model.addAttribute("allCategories", allCategories);

        // Pass the currently selected category ID (can be null for "All")
        model.addAttribute("activeCategoryId", categoryId);

        model.addAttribute("productForm", new ProductCreationDTO());
        model.addAttribute("availableModifierGroups", modifierGroupService.getAllGroups());
        model.addAttribute("pendingSyncCount", productService.getPendingSyncCount());

        // Fetch products: Filtered if ID is provided, otherwise fetch all
        if (categoryId != null) {
            model.addAttribute("products", productService.getProductsByCategory(categoryId));
        } else {
            model.addAttribute("products", productService.getAllProducts());
        }

        return "product/index";
    }

    @PostMapping
    public String createProduct(@RequestParam UUID categoryId,
                                @Valid @ModelAttribute("productForm") ProductCreationDTO dto,
                                BindingResult bindingResult,
                                Model model) {

        // 1. Only attempt to save if basic annotations (@NotBlank, etc.) passed
        if (!bindingResult.hasErrors()) {
            try {
                productService.createProductForCategory(categoryId, dto);
                // Redirect back to the filtered tab where they just created it
                return "redirect:/admin/products?categoryId=" + categoryId;
            } catch (DuplicateResourceException e) {
                // 2. Catch the duplicate error from the Service layer and push it to the UI
                bindingResult.rejectValue("name", "duplicate", e.getMessage());
            }
        }

        // 3. If there are errors (either basic or duplicate), reload the page data
        model.addAttribute("allCategories", categoryService.getAllCategories());
        model.addAttribute("activeCategoryId", categoryId);
        model.addAttribute("availableModifierGroups", modifierGroupService.getAllGroups());
        model.addAttribute("products", productService.getProductsByCategory(categoryId));
        model.addAttribute("pendingSyncCount", productService.getPendingSyncCount());

        // Keeps the slide-over panel open so the user can see the error message
        model.addAttribute("autoOpenModal", true);

        return "product/index";
    }

    @PatchMapping("/{id}/status")
    @ResponseBody
    public ResponseEntity<Void> updateProductStatus(
            @PathVariable UUID id,
            @Valid @RequestBody StatusUpdateDTO statusUpdate) {

        ProductMaster product = productService.getProductById(id);
        product.setIsActive(statusUpdate.getIsActive());
        productService.updateProductStatus(product);

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/sync/publish")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> publishCatalog() {
        int publishedCount = productService.publishPendingChanges();
        return ResponseEntity.ok(Map.of(
                "publishedCount", publishedCount,
                "message", "Catalog successfully published to POS"
        ));
    }

    @PatchMapping("/variants/{variantId}/status")
    @ResponseBody
    public ResponseEntity<Void> updateVariantStatus(
            @PathVariable UUID variantId,
            @Valid @RequestBody StatusUpdateDTO statusUpdate) {

        productService.updateVariantStatus(variantId, statusUpdate.getIsActive());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/edit")
    public String showEditProductForm(@PathVariable UUID id, Model model) {
        ProductMaster product = productService.getProductById(id);

        model.addAttribute("activeMenu", "products");
        model.addAttribute("category", product.getCategory());
        model.addAttribute("productId", id);

        model.addAttribute("productForm", productService.getProductForEdit(id));
        model.addAttribute("availableModifierGroups", modifierGroupService.getAllGroups());

        return "product/edit";
    }

    @PostMapping("/{id}/edit")
    public String updateProduct(@PathVariable UUID id,
                                @RequestParam UUID categoryId,
                                @Valid @ModelAttribute("productForm") ProductCreationDTO dto,
                                BindingResult bindingResult,
                                Model model) {

        if (!bindingResult.hasErrors()) {
            try {
                productService.updateProductFamily(id, dto);
                return "redirect:/admin/products?categoryId=" + categoryId;
            } catch (DuplicateResourceException e) {
                bindingResult.rejectValue("name", "duplicate", e.getMessage());
            }
        }

        // Reload the edit page if errors occurred
        model.addAttribute("category", categoryService.findById(categoryId));
        model.addAttribute("productId", id);
        model.addAttribute("availableModifierGroups", modifierGroupService.getAllGroups());
        return "product/edit";
    }
}