package com.brewshop.admin.auth.user;

import org.springframework.security.core.userdetails.UserDetailsService;

public interface UserService extends UserDetailsService {

    // For when you onboard a new coffee shop owner
    User createTenant(String email, String rawPassword, String tenantId);

}