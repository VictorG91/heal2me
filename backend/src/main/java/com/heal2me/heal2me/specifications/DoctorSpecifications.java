package com.heal2me.heal2me.specifications;

import org.springframework.data.jpa.domain.Specification;

import com.heal2me.heal2me.entities.Appointment;
import com.heal2me.heal2me.entities.Doctor;
import com.heal2me.heal2me.entities.Speciality;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;

public final class DoctorSpecifications {

    private DoctorSpecifications() {
    }

    public static Specification<Doctor> isActive() {
        return (root, query, cb) -> cb.isTrue(root.get("active"));
    }

    public static Specification<Doctor> isApproved() {
        return (root, query, cb) -> cb.isTrue(root.get("approved"));
    }

    public static Specification<Doctor> hasRegion(String region) {
        return (root, query, cb) -> TextPredicates.equalsIgnoreCase(cb, root.get("region"), region);
    }

    public static Specification<Doctor> hasProvince(String province) {
        return (root, query, cb) -> TextPredicates.equalsIgnoreCase(cb, root.get("province"), province);
    }

    public static Specification<Doctor> hasSpeciality(String speciality) {
        return (root, query, cb) -> {
            Subquery<Long> subquery = query.subquery(Long.class);
            Join<Doctor, Speciality> specialities = subquery.correlate(root).join("specialities");
            return cb.exists(subquery.select(specialities.get("id"))
                    .where(TextPredicates.equalsIgnoreCase(cb, specialities.get("name"), speciality)));
        };
    }

    public static Specification<Doctor> specialityContains(String text) {
        return (root, query, cb) -> {
            Subquery<Long> subquery = query.subquery(Long.class);
            Join<Doctor, Speciality> specialities = subquery.correlate(root).join("specialities");
            return cb.exists(subquery.select(specialities.get("id"))
                    .where(TextPredicates.contains(cb, specialities.get("name"), text)));
        };
    }

    public static Specification<Doctor> nameContains(String text) {
        return (root, query, cb) -> cb.or(
                TextPredicates.contains(cb, root.get("name"), text),
                TextPredicates.contains(cb, root.get("lastName"), text));
    }

    public static Specification<Doctor> locationContains(String text) {
        return (root, query, cb) -> cb.or(
                TextPredicates.contains(cb, root.get("region"), text),
                TextPredicates.contains(cb, root.get("province"), text));
    }

    /** Doctores con los que el paciente tiene o ha tenido alguna cita. */
    public static Specification<Doctor> attends(Long userId) {
        return (root, query, cb) -> {
            Subquery<Long> subquery = query.subquery(Long.class);
            Root<Appointment> appointment = subquery.from(Appointment.class);
            return cb.exists(subquery.select(appointment.get("id")).where(
                    cb.equal(appointment.get("doctor").get("id"), root.get("id")),
                    cb.equal(appointment.get("user").get("id"), userId)));
        };
    }
}
