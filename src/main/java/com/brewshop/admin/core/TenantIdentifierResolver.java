package com.brewshop.admin.core;

import org.hibernate.context.spi.CurrentTenantIdentifierResolver;
import org.springframework.stereotype.Component;

@Component
public class TenantIdentifierResolver implements CurrentTenantIdentifierResolver<String> {

    @Override
    public String resolveCurrentTenantIdentifier() {
        String tenantId = TenantContext.getCurrentTenant();

        if (tenantId != null) {
            return tenantId;
        }

        return "demo-brew-shop";
    }

    @Override
    public boolean validateExistingCurrentSessions() {
        return true;
    }
}