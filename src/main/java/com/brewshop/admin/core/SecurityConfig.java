package com.brewshop.admin.core;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.ignoringRequestMatchers("/api/v1/sync/**"))

                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/css/**", "/js/**", "/images/**").permitAll()
                        .requestMatchers("/admin/system/tenants/new").hasRole("SUPER_ADMIN")
                        .requestMatchers("/admin/system/**").denyAll()

                        .requestMatchers("/api/v1/sync/**").permitAll()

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
