package com.brewshop.admin.core;

import com.brewshop.admin.auth.user.User; // Ensure you import your User entity
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

@Component
public class TenantFilter extends OncePerRequestFilter {

    private static final String BRANCH_KEY_HEADER = "X-Branch-Key";
    private final BranchApiKeyRepository apiKeyRepository;

    public TenantFilter(BranchApiKeyRepository apiKeyRepository) {
        this.apiKeyRepository = apiKeyRepository;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        String branchKey = request.getHeader(BRANCH_KEY_HEADER);

        // 1. DOOR A: MACHINE TRAFFIC (POS)
        if (branchKey != null && !branchKey.trim().isEmpty()) {
            Optional<BranchApiKey> keyRecord = apiKeyRepository.findByApiKeyAndIsActiveTrue(branchKey);

            if (keyRecord.isPresent()) {
                TenantContext.setCurrentTenant(keyRecord.get().getTenantId());
                TenantContext.setCurrentBranch(keyRecord.get().getBranchId());
            } else {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid or revoked Branch API Key");
                return;
            }
        }
        // 2. DOOR B: HUMAN TRAFFIC (Spring Security Session)
        else {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();

            // Check if there is an active session and the principal is our custom User object
            if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof User loggedInUser) {
                // Instantly pull the tenant ID from the logged-in user's memory profile
                TenantContext.setCurrentTenant(loggedInUser.getTenantId());
            }
        }

        try {
            // 3. Continue the journey to the Controller
            filterChain.doFilter(request, response);
        } finally {
            // 4. CRITICAL CLEANUP
            TenantContext.clear();
        }
    }
}