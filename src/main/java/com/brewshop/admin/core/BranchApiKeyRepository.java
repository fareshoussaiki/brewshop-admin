package com.brewshop.admin.core;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BranchApiKeyRepository extends JpaRepository<BranchApiKey, UUID> {

    // Spring magically writes the SQL to find an active key
    Optional<BranchApiKey> findByApiKeyAndIsActiveTrue(String apiKey);
}