package com.heal2me.heal2me.specifications;

import java.time.LocalDateTime;

import org.springframework.data.jpa.domain.Specification;

import com.heal2me.heal2me.entities.Appointment;
import com.heal2me.heal2me.entities.AppointmentStatus;

public final class AppointmentSpecifications {

    private AppointmentSpecifications() {
    }

    public static Specification<Appointment> hasDoctor(String doctorDni) {
        return (root, query, cb) -> cb.equal(root.get("doctor").get("dni"), doctorDni);
    }

    public static Specification<Appointment> hasDoctorId(Long doctorId) {
        return (root, query, cb) -> cb.equal(root.get("doctor").get("id"), doctorId);
    }

    public static Specification<Appointment> hasUser(String userDni) {
        return (root, query, cb) -> cb.equal(root.get("user").get("dni"), userDni);
    }

    public static Specification<Appointment> hasStatus(String status) {
        return (root, query, cb) -> cb.equal(root.get("status"), status);
    }

    public static Specification<Appointment> isAfter(LocalDateTime date) {
        return (root, query, cb) -> cb.greaterThan(root.get("appointmentsDate"), date);
    }

    public static Specification<Appointment> isBefore(LocalDateTime date) {
        return (root, query, cb) -> cb.lessThan(root.get("appointmentsDate"), date);
    }

    /** Desde {@code start}, incluido. */
    public static Specification<Appointment> isFrom(LocalDateTime start) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("appointmentsDate"), start);
    }

    public static Specification<Appointment> isAt(LocalDateTime date) {
        return (root, query, cb) -> cb.equal(root.get("appointmentsDate"), date);
    }

    /** Incluye las citas antiguas que se guardaron sin estado. */
    public static Specification<Appointment> isNotCanceled() {
        return (root, query, cb) -> cb.or(
                cb.isNull(root.get("status")),
                cb.notEqual(root.get("status"), AppointmentStatus.CANCELED));
    }
}
