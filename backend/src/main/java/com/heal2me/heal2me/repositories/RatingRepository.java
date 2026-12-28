package com.heal2me.heal2me.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.heal2me.heal2me.entities.Doctor;
import com.heal2me.heal2me.entities.Rating;
import com.heal2me.heal2me.entities.User;

public interface RatingRepository extends JpaRepository<Rating, Long>, JpaSpecificationExecutor<Rating> {

    @Override
    @EntityGraph(attributePaths = { "doctor", "user" })
    List<Rating> findAll();

    @Override
    @EntityGraph(attributePaths = { "doctor", "user" })
    List<Rating> findAll(Specification<Rating> specification);

    @Query("SELECT AVG(r.rating) FROM Rating r WHERE UPPER(r.doctor.dni) = UPPER(:doctorDni)")
    Optional<Double> findAverageByDoctor(@Param("doctorDni") String doctorDni);

    boolean existsByUserAndDoctor(User user, Doctor doctor);

    Optional<Rating> findFirstByDoctorDniAndUserDniOrderByDateDesc(String doctorDni, String userDni);

    boolean existsByIdAndUserDni(Long id, String userDni);
}
