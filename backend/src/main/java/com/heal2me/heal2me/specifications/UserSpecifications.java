package com.heal2me.heal2me.specifications;

import org.springframework.data.jpa.domain.Specification;

import com.heal2me.heal2me.entities.Appointment;
import com.heal2me.heal2me.entities.User;

import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;

public final class UserSpecifications {

    private UserSpecifications() {
    }

    public static Specification<User> isActive() {
        return (root, query, cb) -> cb.isTrue(root.get("active"));
    }

    public static Specification<User> nameContainsOrDniIs(String text) {
        return (root, query, cb) -> cb.or(
                TextPredicates.contains(cb, root.get("name"), text),
                TextPredicates.contains(cb, root.get("lastName"), text),
                TextPredicates.equalsIgnoreCase(cb, root.get("dni"), text));
    }

    /** Pacientes que tienen o han tenido alguna cita con el doctor. */
    public static Specification<User> isPatientOf(Long doctorId) {
        return (root, query, cb) -> {
            Subquery<Long> subquery = query.subquery(Long.class);
            Root<Appointment> appointment = subquery.from(Appointment.class);
            return cb.exists(subquery.select(appointment.get("id")).where(
                    cb.equal(appointment.get("user").get("id"), root.get("id")),
                    cb.equal(appointment.get("doctor").get("id"), doctorId)));
        };
    }
}
