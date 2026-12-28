package com.heal2me.heal2me.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.heal2me.heal2me.entities.DoctorAccess;

public interface DoctorAccessRepository extends JpaRepository<DoctorAccess, Long> {

    Optional<DoctorAccess> findByDoctorDni(String dni);
}
