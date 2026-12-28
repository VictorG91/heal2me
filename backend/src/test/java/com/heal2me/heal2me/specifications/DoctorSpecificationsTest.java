package com.heal2me.heal2me.specifications;

import static com.heal2me.heal2me.specifications.DoctorSpecifications.attends;
import static com.heal2me.heal2me.specifications.DoctorSpecifications.hasSpeciality;
import static com.heal2me.heal2me.specifications.DoctorSpecifications.locationContains;
import static com.heal2me.heal2me.specifications.DoctorSpecifications.nameContains;
import static com.heal2me.heal2me.specifications.DoctorSpecifications.specialityContains;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.jpa.domain.Specification;

import com.heal2me.heal2me.entities.Appointment;
import com.heal2me.heal2me.entities.Doctor;
import com.heal2me.heal2me.entities.Speciality;
import com.heal2me.heal2me.entities.User;
import com.heal2me.heal2me.repositories.DoctorRepository;

@DataJpaTest
class DoctorSpecificationsTest {

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private TestEntityManager entityManager;

    private User patient;

    @BeforeEach
    void setUp() {
        Speciality cardiology = speciality("Cardiología");
        Speciality pediatrics = speciality("Pediatría");
        Doctor ana = doctor("Ana", "García", "11111111A", "Madrid", Set.of(cardiology, pediatrics));
        doctor("Luis", "Pérez", "22222222B", "Barcelona", Set.of(pediatrics));
        doctor("Eva", "Ruiz", "33333333C", null, Set.of());

        patient = new User();
        patient.setName("Paciente");
        patient.setDni("44444444D");
        entityManager.persist(patient);

        // Dos citas con la misma doctora: no debe salir repetida
        appointment(ana, cardiology);
        appointment(ana, pediatrics);
        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void filtersBySpecialityIgnoringCase() {
        assertThat(names(hasSpeciality("PEDIATRÍA"))).containsExactlyInAnyOrder("Ana", "Luis");
    }

    @Test
    void searchMatchesPartOfNameOrSpeciality() {
        assertThat(names(nameContains("garc"))).containsExactly("Ana");
        assertThat(names(specialityContains("cardio"))).containsExactly("Ana");
    }

    @Test
    void locationSearchSkipsDoctorsWithoutLocation() {
        assertThat(names(locationContains("barce"))).containsExactly("Luis");
    }

    @Test
    void wildcardsAreLiteralText() {
        assertThat(names(nameContains("%"))).isEmpty();
        assertThat(names(nameContains("_"))).isEmpty();
    }

    @Test
    void returnsEachDoctorOfAPatientOnce() {
        assertThat(names(attends(patient.getId()))).containsExactly("Ana");
    }

    private List<String> names(Specification<Doctor> specification) {
        return doctorRepository.findAll(specification).stream().map(Doctor::getName).toList();
    }

    private Speciality speciality(String name) {
        Speciality speciality = new Speciality();
        speciality.setName(name);
        return entityManager.persist(speciality);
    }

    private Doctor doctor(String name, String lastName, String dni, String location, Set<Speciality> specialities) {
        Doctor doctor = new Doctor();
        doctor.setName(name);
        doctor.setLastName(lastName);
        doctor.setDni(dni);
        doctor.setRegion(location);
        doctor.setProvince(location);
        doctor.setSpecialities(specialities);
        return entityManager.persist(doctor);
    }

    private void appointment(Doctor doctor, Speciality speciality) {
        Appointment appointment = new Appointment();
        appointment.setDoctor(doctor);
        appointment.setUser(patient);
        appointment.setSpeciality(speciality);
        appointment.setAppointmentsDate(LocalDateTime.now());
        entityManager.persist(appointment);
    }
}
