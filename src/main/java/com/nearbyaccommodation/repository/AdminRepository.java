package com.nearbyaccommodation.repository;

import com.nearbyaccommodation.entity.Admin;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdminRepository extends JpaRepository<Admin, Long> {

    boolean existsByUserEmailIgnoreCase(String email);

    java.util.Optional<Admin> findByUserUserId(Long userId);
}
