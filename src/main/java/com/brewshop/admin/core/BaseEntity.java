package com.brewshop.admin.core;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import org.hibernate.annotations.TenantId;
import lombok.Getter;
import lombok.Setter;

@MappedSuperclass
@Getter
@Setter
public abstract class BaseEntity {

    @TenantId
    @Column(name = "tenant_id", nullable = false)
    private String tenantId;

}