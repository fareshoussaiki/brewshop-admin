package com.brewshop.admin.catalog.category;

import java.util.List;
import java.util.UUID;

public interface CategoryService {

    List<Category> getAllCategories();

    Category createCategory(CategoryCreationDTO dto);

    Category findById(UUID id); // <--- Add this
}
