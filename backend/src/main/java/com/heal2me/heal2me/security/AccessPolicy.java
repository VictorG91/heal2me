package com.heal2me.heal2me.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import com.heal2me.heal2me.repositories.AppointmentRepository;
import com.heal2me.heal2me.repositories.DoctorRepository;
import com.heal2me.heal2me.repositories.RatingRepository;
import com.heal2me.heal2me.repositories.UserRepository;

import lombok.RequiredArgsConstructor;

/**
 * Reglas de acceso a los datos, para usar desde {@code @PreAuthorize("@access...")}.
 * Se comprueba siempre el rol además del DNI, porque una misma persona puede ser doctor y paciente.
 */
@Component("access")
@RequiredArgsConstructor
public class AccessPolicy {

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final RatingRepository ratingRepository;
    private final UserRepository userRepository;

    public boolean isUser(String dni) {
        return hasRole("ROLE_USER") && currentDni().equalsIgnoreCase(dni);
    }

    public boolean isDoctor(String dni) {
        return hasRole("ROLE_DOCTOR") && currentDni().equalsIgnoreCase(dni);
    }

    public boolean isUserId(Long id) {
        return hasRole("ROLE_USER") && userRepository.existsByIdAndDni(id, currentDni());
    }

    public boolean isDoctorId(Long id) {
        return hasRole("ROLE_DOCTOR") && doctorRepository.existsByIdAndDni(id, currentDni());
    }

    /** El doctor o el paciente de la cita. */
    public boolean ownsAppointment(Long id) {
        return hasRole("ROLE_USER") && appointmentRepository.existsByIdAndUserDni(id, currentDni())
                || hasRole("ROLE_DOCTOR") && appointmentRepository.existsByIdAndDoctorDni(id, currentDni());
    }

    /**
     * Un paciente pide citas para sí mismo; un doctor, solo para quien ya es paciente suyo.
     * Sin ese límite, un doctor podría ver los datos de cualquiera creándole una cita.
     */
    public boolean canCreateAppointment(String userDni, String doctorDni) {
        return isUser(userDni)
                || isDoctor(doctorDni)
                        && appointmentRepository.existsByDoctorDniAndUserDniIgnoreCase(currentDni(), userDni);
    }

    public boolean ownsRating(Long id) {
        return hasRole("ROLE_USER") && ratingRepository.existsByIdAndUserDni(id, currentDni());
    }

    private static String currentDni() {
        return authentication().getName();
    }

    private static boolean hasRole(String role) {
        return authentication().getAuthorities().stream()
                .anyMatch(authority -> role.equals(authority.getAuthority()));
    }

    private static Authentication authentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }
}
