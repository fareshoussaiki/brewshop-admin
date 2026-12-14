package com.brewshop.admin.core;

import com.brewshop.admin.auth.user.User;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

public class TenantFilter extends OncePerRequestFilter {

    private static final String BRANCH_KEY_HEADER = "X-Branch-Key";
    private final BranchApiKeyRepository apiKeyRepository;

    private final RequestMatcher syncRequests;

    public TenantFilter(BranchApiKeyRepository apiKeyRepository, RequestMatcher syncRequests) {
        this.apiKeyRepository = apiKeyRepository;
        this.syncRequests = syncRequests;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {
        TenantContext.clear();
        try {
            if (syncRequests.matches(request)) {
                if (!bindBranch(request)) {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    return;
                }
            } else {
                Authentication auth = SecurityContextHolder.getContext().getAuthentication();
                if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof User user) {
                    TenantContext.setCurrentTenant(user.getTenantId());
                }
            }
            filterChain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }

    private boolean bindBranch(HttpServletRequest request) {
        var keys = Collections.list(request.getHeaders(BRANCH_KEY_HEADER));
        if (keys.size() != 1 || !StringUtils.hasText(keys.get(0))) {
            return false;
        }
        BranchApiKey branch = apiKeyRepository.findByApiKeyAndIsActiveTrue(keys.get(0)).orElse(null);
        if (branch == null || !branch.isActive() || !StringUtils.hasText(branch.getTenantId())
                || !StringUtils.hasText(branch.getBranchId())) {
            return false;
        }
        TenantContext.setCurrentTenant(branch.getTenantId());
        TenantContext.setCurrentBranch(branch.getBranchId());
        return true;
    }
}
