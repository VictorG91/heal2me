package com.heal2me.heal2me.repositories;

import java.util.List;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.heal2me.heal2me.entities.Appointment;

public interface AppointmentRepository extends JpaRepository<Appointment, Long>, JpaSpecificationExecutor<Appointment> {

    @Override
    @EntityGraph(attributePaths = { "doctor", "user", "speciality" })
    List<Appointment> findAll(Specification<Appointment> specification);

    boolean existsByIdAndDoctorDni(Long id, String doctorDni);

    boolean existsByIdAndUserDni(Long id, String userDni);

    boolean existsByDoctorDniAndUserDniIgnoreCase(String doctorDni, String userDni);
}
