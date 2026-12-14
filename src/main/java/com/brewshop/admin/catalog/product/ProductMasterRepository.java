package com.brewshop.admin.catalog.product;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ProductMasterRepository extends JpaRepository<ProductMaster, UUID> {

    List<ProductMaster> findByCategoryId(UUID categoryId);

    boolean existsByCategoryIdAndDisplayName(UUID categoryId, String name);

    ProductMaster findByIdAndCategoryId(UUID productId, UUID categoryId);

    @EntityGraph(attributePaths = {"variants", "modifierGroups"})
    List<ProductMaster> findBySyncStatus(SyncStatus syncStatus);

    long countBySyncStatus(SyncStatus syncStatus);

    long countByCategoryId(UUID categoryId);

    // Check for duplicates within a specific category
    boolean existsByDisplayNameIgnoreCaseAndCategoryId(String displayName, UUID categoryId);

    // Check for duplicates during an edit, ensuring we ignore the current product
    boolean existsByDisplayNameIgnoreCaseAndCategoryIdAndIdNot(String displayName, UUID categoryId, UUID id);
}