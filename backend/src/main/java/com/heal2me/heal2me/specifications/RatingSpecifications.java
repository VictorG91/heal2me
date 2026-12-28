package com.heal2me.heal2me.specifications;

import org.springframework.data.jpa.domain.Specification;

import com.heal2me.heal2me.entities.Rating;

public final class RatingSpecifications {

    private RatingSpecifications() {
    }

    public static Specification<Rating> hasDoctor(String doctorDni) {
        return (root, query, cb) -> TextPredicates.equalsIgnoreCase(cb, root.get("doctor").get("dni"), doctorDni);
    }

    public static Specification<Rating> hasUser(String userDni) {
        return (root, query, cb) -> TextPredicates.equalsIgnoreCase(cb, root.get("user").get("dni"), userDni);
    }
}
