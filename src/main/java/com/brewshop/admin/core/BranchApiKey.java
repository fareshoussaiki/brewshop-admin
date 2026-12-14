package com.brewshop.admin.core;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.util.UUID;

@Entity
@Table(name = "branch_api_keys")
@Getter
@Setter
public class BranchApiKey {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "api_key", unique = true, nullable = false)
    private String apiKey;

    @Column(name = "tenant_id", nullable = false)
    private String tenantId;

    @Column(name = "branch_id", nullable = false)
    private String branchId;

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true; // Allows you to instantly lock out a stolen tablet
}