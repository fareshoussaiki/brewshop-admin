package com.brewshop.admin.core;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 1. Disable CSRF (Cross-Site Request Forgery) protection
                // (Leaving this disabled means your Thymeleaf POST forms will continue to work without needing hidden CSRF tokens)
                .csrf(AbstractHttpConfigurer::disable)

                // 2. Configure our endpoint rules
                .authorizeHttpRequests(auth -> auth
                        // Allow public access to the custom login page and standard static assets (CSS, JS)
                        .requestMatchers("/login", "/css/**", "/js/**", "/images/**").permitAll()
                        .requestMatchers("/admin/system/tenants/new").permitAll()

                        // Allow anyone to hit the sync endpoints so the local POS app can download the menu
                        .requestMatchers("/api/v1/sync/**").permitAll()

                        // Lock down all admin dashboard routes (requires the user to be logged in)
                        .requestMatchers("/admin/**").authenticated()

                        // Any other request must also be authenticated as a catch-all security measure
                        .anyRequest().authenticated()
                )

                // 3. Configure the Session-based Form Login
                .formLogin(form -> form
                        .loginPage("/login") // Tells Spring Security to use your custom AuthController
                        .defaultSuccessUrl("/admin/products", true) // Redirect here after a successful login
                        .permitAll()
                )

                // 4. Configure Session Logout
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