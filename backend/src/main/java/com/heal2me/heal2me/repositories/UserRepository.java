package com.heal2me.heal2me.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.heal2me.heal2me.entities.User;

public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {

    Optional<User> findByDniIgnoreCase(String dni);

    boolean existsByDniIgnoreCase(String dni);

    boolean existsByIdAndDni(Long id, String dni);
}
