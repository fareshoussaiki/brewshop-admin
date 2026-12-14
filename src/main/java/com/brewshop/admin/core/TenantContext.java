package com.brewshop.admin.core;

public class TenantContext {

    private static final ThreadLocal<String> currentTenant = new ThreadLocal<>();
    private static final ThreadLocal<String> currentBranch = new ThreadLocal<>(); // New pocket

    public static void setCurrentTenant(String tenantId) {
        currentTenant.set(tenantId);
    }

    public static String getCurrentTenant() {
        return currentTenant.get();
    }

    public static void setCurrentBranch(String branchId) {
        currentBranch.set(branchId);
    }

    public static String getCurrentBranch() {
        return currentBranch.get();
    }

    public static void clear() {
        currentTenant.remove();
        currentBranch.remove();
    }
}