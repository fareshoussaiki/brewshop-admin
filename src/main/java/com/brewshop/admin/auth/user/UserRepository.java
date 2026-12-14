package com.brewshop.admin.auth.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    // Spring Security will use this to find the user during login
    boolean existsByRole(Role role);

    boolean existsByEmailIgnoreCase(String email);

    Optional<User> findByEmail(String email);

}