package com.example.microservice.customer_tut.repository;

import com.example.microservice.customer_tut.model.ERole;
import com.example.microservice.customer_tut.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Integer> {
    Optional<Role> findByName(ERole name);
}
