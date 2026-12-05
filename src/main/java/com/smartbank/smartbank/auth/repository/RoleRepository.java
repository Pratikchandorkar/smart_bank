package com.smartbank.smartbank.auth.repository;



import org.springframework.data.jpa.repository.JpaRepository;

import com.smartbank.smartbank.auth.entity.Role;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByName(Role.RoleName name);
}
