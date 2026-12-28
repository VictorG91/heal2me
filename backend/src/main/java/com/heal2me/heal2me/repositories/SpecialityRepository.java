package com.heal2me.heal2me.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.heal2me.heal2me.entities.Speciality;

public interface SpecialityRepository extends JpaRepository<Speciality, Long> {

    Optional<Speciality> findByNameIgnoreCase(String name);
}
