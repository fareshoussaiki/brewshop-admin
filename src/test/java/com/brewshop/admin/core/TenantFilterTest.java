package com.brewshop.admin.core;

import com.brewshop.admin.auth.user.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TenantFilterTest {
    private final BranchApiKeyRepository keys = mock(BranchApiKeyRepository.class);
    private final TenantFilter filter = new TenantFilter(keys,
            PathPatternRequestMatcher.withDefaults().matcher("/api/v1/sync/**"));
    private final MockHttpServletResponse response = new MockHttpServletResponse();

    @AfterEach
    void cleanup() {
        SecurityContextHolder.clearContext();
        assertNull(TenantContext.getCurrentTenant());
        assertNull(TenantContext.getCurrentBranch());
    }

    private void signIn() {
        User user = User.builder().tenantId("dashboard").build();
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(user, null, List.of()));
    }

    private MockHttpServletRequest sync(String endpoint) {
        String method = endpoint.equals("orders") ? "POST" : "GET";
        var request = new MockHttpServletRequest(method, "/shop/api/v1/sync/" + endpoint);
        request.setContextPath("/shop");
        request.addHeader("X-Tenant-ID", "ignored");
        return request;
    }

    private void reject(MockHttpServletRequest request) throws Exception {
        filter.doFilter(request, response, (req, res) -> fail("Unexpected controller access"));
        assertEquals(401, response.getStatus());
    }

    @ParameterizedTest
    @ValueSource(strings = {"catalog", "inventory", "orders"})
    void sessionCannotReplaceKey(String endpoint) throws Exception {
        signIn();
        reject(sync(endpoint));
        verifyNoInteractions(keys);
    }

    @ParameterizedTest
    @ValueSource(strings = {" ", "unknown", "revoked", "duplicate"})
    void rejectsBadHeaders(String value) throws Exception {
        var request = sync("orders");
        request.addHeader("X-Branch-Key", value);
        if (value.equals("duplicate")) {
            request.addHeader("X-Branch-Key", "another");
        }
        reject(request);
    }

    @ParameterizedTest
    @ValueSource(strings = {"catalog", "inventory", "orders"})
    void bindsOnlyTheRegisteredBranch(String endpoint) throws Exception {
        var branch = new BranchApiKey();
        branch.setTenantId("shop");
        branch.setBranchId("counter");
        when(keys.findByApiKeyAndIsActiveTrue("valid")).thenReturn(Optional.of(branch));
        var request = sync(endpoint);
        request.addHeader("X-Branch-Key", "valid");
        filter.doFilter(request, response, (req, res) -> {
            assertEquals("shop", TenantContext.getCurrentTenant());
            assertEquals("counter", TenantContext.getCurrentBranch());
            response.setStatus(204);
        });
        assertEquals(204, response.getStatus());
    }

    @Test
    void dashboardIgnoresBranchHeader() throws Exception {
        signIn();
        var request = new MockHttpServletRequest("GET", "/admin/products");
        request.addHeader("X-Branch-Key", "ignored");
        filter.doFilter(request, response, (req, res) -> {
            assertEquals("dashboard", TenantContext.getCurrentTenant());
            assertNull(TenantContext.getCurrentBranch());
            response.setStatus(204);
        });
        assertEquals(204, response.getStatus());
        verifyNoInteractions(keys);
    }
}
