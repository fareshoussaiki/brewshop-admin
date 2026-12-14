package com.brewshop.admin.catalog.category;

import com.brewshop.admin.catalog.product.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Controller
@RequestMapping("/admin/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;
    private final ProductService productService;

    @GetMapping
    public String viewCategories(Model model) {
        model.addAttribute("activeMenu", "categories");
        model.addAttribute("categoryForm", new CategoryCreationDTO());

        List<Category> categories = categoryService.getAllCategories();
        model.addAttribute("categories", categories);

        Map<UUID, Long> productCounts = new HashMap<>();
        for (Category category : categories) {
            productCounts.put(category.getId(), productService.countProductsByCategory(category.getId()));
        }
        model.addAttribute("productCounts", productCounts);
        return "category/index";
    }

    @PostMapping
    public String createCategory(@Valid @ModelAttribute("categoryForm") CategoryCreationDTO dto,
                                 BindingResult bindingResult,
                                 Model model) {
        if (bindingResult.hasErrors()) {
            // If validation fails, reload the list so the table doesn't disappear!
            model.addAttribute("categories", categoryService.getAllCategories());
            return "category/index";
        }

        categoryService.createCategory(dto);
        return "redirect:/admin/categories"; // Refresh the page to show the new category
    }
}