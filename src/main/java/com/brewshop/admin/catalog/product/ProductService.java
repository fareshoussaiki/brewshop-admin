package com.brewshop.admin.catalog.product;

import java.util.List;
import java.util.UUID;

public interface ProductService {

    List<ProductMaster> getAllProducts();

    List<ProductMaster> getProductsByCategory(UUID categoryId);

    ProductMaster createProductForCategory(UUID categoryId, ProductCreationDTO dto);

    ProductMaster getProductById(UUID id);

    ProductMaster updateProductStatus(ProductMaster product);

    long getPendingSyncCount();

    int publishPendingChanges();

    ProductVariant updateVariantStatus(UUID variantId, Boolean isActive);

    ProductCreationDTO getProductForEdit(UUID productId);

    void updateProductFamily(UUID productId, ProductCreationDTO dto);

    long countProductsByCategory(UUID categoryId);

}