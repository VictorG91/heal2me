package com.heal2me.heal2me.security;

import org.springframework.stereotype.Component;

import com.heal2me.heal2me.entities.Doctor;
import com.heal2me.heal2me.repositories.AdminRepository;
import com.heal2me.heal2me.repositories.DoctorRepository;
import com.heal2me.heal2me.repositories.UserRepository;

import lombok.RequiredArgsConstructor;

/** Indica si una cuenta puede usar la aplicación en este momento. */
@Component
@RequiredArgsConstructor
public class AccountStatus {

    private final AdminRepository adminRepository;
    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;

    public boolean isEnabled(String role, String dni) {
        return switch (role) {
            case "admin" -> adminRepository.existsByDni(dni);
            case "doctor" -> doctorRepository.findByDniIgnoreCase(dni)
                    .filter(Doctor::isApproved)
                    .filter(doctor -> isNotDisabled(doctor.getActive()))
                    .isPresent();
            case "user" -> userRepository.findByDniIgnoreCase(dni)
                    .filter(user -> isNotDisabled(user.getActive()))
                    .isPresent();
            default -> false;
        };
    }

    /** La columna admite nulos: solo está desactivado quien lo tiene puesto a false. */
    private static boolean isNotDisabled(Boolean active) {
        return !Boolean.FALSE.equals(active);
    }
}
