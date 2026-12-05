package com.smartbank.smartbank.auth.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.smartbank.smartbank.auth.entity.User;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
}
