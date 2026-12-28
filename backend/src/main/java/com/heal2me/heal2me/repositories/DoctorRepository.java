package com.heal2me.heal2me.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.heal2me.heal2me.entities.Doctor;

import jakarta.persistence.LockModeType;

public interface DoctorRepository extends JpaRepository<Doctor, Long>, JpaSpecificationExecutor<Doctor> {

    Optional<Doctor> findByDniIgnoreCase(String dni);

    /** Bloquea al doctor hasta el fin de la transacción, para que dos reservas suyas no se crucen. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT d FROM Doctor d WHERE UPPER(d.dni) = UPPER(:dni)")
    Optional<Doctor> findByDniForUpdate(@Param("dni") String dni);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Doctor> findWithLockById(Long id);

    boolean existsByDniIgnoreCase(String dni);

    boolean existsByMedicalReg(Integer medicalReg);

    boolean existsByIdAndDni(Long id, String dni);
}
