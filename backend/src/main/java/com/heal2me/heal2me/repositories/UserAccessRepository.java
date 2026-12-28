package com.heal2me.heal2me.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.heal2me.heal2me.entities.UserAccess;

public interface UserAccessRepository extends JpaRepository<UserAccess, Long> {

    Optional<UserAccess> findByUserDni(String dni);
}
