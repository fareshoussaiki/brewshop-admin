package com.brewshop.admin.auth.user;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("demo")
public class SuperAdminInitializer implements ApplicationRunner {
    static final String SYSTEM_TENANT = "system";
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final Environment environment;

    public SuperAdminInitializer(UserRepository users, PasswordEncoder encoder, Environment environment) {
        this.users = users;
        this.encoder = encoder;
        this.environment = environment;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (users.existsByRole(Role.SUPER_ADMIN)) {
            return;
        }

        String email = environment.getRequiredProperty("SUPER_ADMIN_EMAIL").strip();
        String password = environment.getRequiredProperty("SUPER_ADMIN_PASSWORD");
        if (!email.matches("[^@ ]+@[^@ ]+") || password.isBlank()
                || password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            throw new IllegalStateException("Provide a valid demo email and a password of 12+ characters (max 72 bytes).");
        }
        if (users.existsByEmailIgnoreCase(email)) {
            throw new IllegalStateException("Choose a separate email for the demo super admin.");
        }

        users.save(User.builder()
                .email(email)
                .password(encoder.encode(password))
                .role(Role.SUPER_ADMIN)
                .tenantId(SYSTEM_TENANT)
                .isActive(true)
                .build());
    }
}
