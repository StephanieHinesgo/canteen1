package com.fruitshop.user.repository;

import com.fruitshop.user.entity.AppUser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByUsername(String username);

    boolean existsByUsername(String username);

    Page<AppUser> findByRole(String role, Pageable pageable);

    Page<AppUser> findByRoleAndStatus(String role, Boolean status, Pageable pageable);
}
