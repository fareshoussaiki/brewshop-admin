package com.brewshop.admin.auth.user;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Invalid email or password."));
    }


    @Override
    @Transactional
    public User createTenant(String email, String rawPassword, String tenantId) {

        if (tenantId == null || tenantId.isBlank()
                || SuperAdminInitializer.SYSTEM_TENANT.equalsIgnoreCase(tenantId.strip())) {
            throw new IllegalArgumentException("Choose a valid client tenant ID.");
        }
        tenantId = tenantId.strip();
        email = email.strip();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("Email already in use.");
        }

        User newUser = User.builder()
                .email(email)
                .password(passwordEncoder.encode(rawPassword))
                .role(Role.TENANT_ADMIN)
                .tenantId(tenantId)
                .isActive(true)
                .build();

        return userRepository.save(newUser);
    }
}