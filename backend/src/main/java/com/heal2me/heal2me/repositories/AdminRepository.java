package com.heal2me.heal2me.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.heal2me.heal2me.entities.Admin;

public interface AdminRepository extends JpaRepository<Admin, Long> {

    Optional<Admin> findByDni(String dni);

    boolean existsByDni(String dni);
}
