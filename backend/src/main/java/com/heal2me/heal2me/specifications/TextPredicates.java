package com.heal2me.heal2me.specifications;

import java.util.Locale;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;

/** Comparaciones de texto sin distinguir mayúsculas; % y _ se tratan como texto literal. */
final class TextPredicates {

    private static final char ESCAPE = '!';

    private TextPredicates() {
    }

    static Predicate contains(CriteriaBuilder cb, Expression<String> field, String text) {
        String escaped = text.toLowerCase(Locale.ROOT)
                .replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_");
        return cb.like(cb.lower(field), "%" + escaped + "%", ESCAPE);
    }

    static Predicate equalsIgnoreCase(CriteriaBuilder cb, Expression<String> field, String text) {
        return cb.equal(cb.lower(field), text.toLowerCase(Locale.ROOT));
    }
}
