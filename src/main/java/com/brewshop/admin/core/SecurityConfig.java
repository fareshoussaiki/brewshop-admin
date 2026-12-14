package com.brewshop.admin.core;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, BranchApiKeyRepository keys) throws Exception {
        var sync = PathPatternRequestMatcher.withDefaults().matcher("/api/v1/sync/**");
        http
                .addFilterBefore(new TenantFilter(keys, sync), AuthorizationFilter.class)
                .csrf(csrf -> csrf.ignoringRequestMatchers(sync))

                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/css/**", "/js/**", "/images/**").permitAll()
                        .requestMatchers("/admin/system/tenants/new").hasRole("SUPER_ADMIN")
                        .requestMatchers("/admin/system/**").denyAll()

                        .requestMatchers(sync).access((authentication, context) ->
                                new AuthorizationDecision(TenantContext.getCurrentBranch() != null))

                        .requestMatchers("/admin/**").hasAnyRole("TENANT_ADMIN", "MANAGER")

                        .anyRequest().authenticated()
                )

                .formLogin(form -> form
                        .loginPage("/login") // Tells Spring Security to use your custom AuthController
                        .successHandler((request, response, auth) -> {
                            boolean platformAdmin = auth.getAuthorities().stream()
                                    .anyMatch(a -> "ROLE_SUPER_ADMIN".equals(a.getAuthority()));
                            String target = platformAdmin ? "/admin/system/tenants/new" : "/admin/products";
                            response.sendRedirect(request.getContextPath() + target);
                        })
                        .permitAll()
                )

                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                );

        return http.build();
    }


    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
