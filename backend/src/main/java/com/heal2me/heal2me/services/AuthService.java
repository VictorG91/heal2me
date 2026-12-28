package com.heal2me.heal2me.services;

import java.util.Locale;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.heal2me.heal2me.dto.request.LoginRequest;
import com.heal2me.heal2me.dto.response.LoginResponse;
import com.heal2me.heal2me.entities.Admin;
import com.heal2me.heal2me.entities.DoctorAccess;
import com.heal2me.heal2me.entities.UserAccess;
import com.heal2me.heal2me.exceptions.AccountUnavailableException;
import com.heal2me.heal2me.exceptions.InvalidCredentialsException;
import com.heal2me.heal2me.repositories.AdminRepository;
import com.heal2me.heal2me.repositories.DoctorAccessRepository;
import com.heal2me.heal2me.repositories.UserAccessRepository;
import com.heal2me.heal2me.security.AccountStatus;
import com.heal2me.heal2me.security.LoginAttemptLimiter;
import com.heal2me.heal2me.security.jwt.JwtTokenProvider;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final String DOCTOR_ROLE = "doctor";
    private static final String ADMIN_ROLE = "admin";

    private final UserAccessRepository userAccessRepository;
    private final DoctorAccessRepository doctorAccessRepository;
    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final LoginAttemptLimiter loginAttemptLimiter;
    private final AccountStatus accountStatus;

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request, String clientIp) {
        String attemptKey = String.join("|", request.role(), request.dni().toUpperCase(Locale.ROOT), clientIp);
        loginAttemptLimiter.register(attemptKey);
        findPassword(request)
                .filter(password -> passwordEncoder.matches(request.password(), password))
                .orElseThrow(() -> new InvalidCredentialsException("Credenciales inválidas"));
        loginAttemptLimiter.reset(attemptKey);

        // Después de la contraseña, para no revelar a cualquiera el estado de una cuenta
        if (DOCTOR_ROLE.equals(request.role()) && !isApprovedDoctor(request.dni())) {
            throw new AccountUnavailableException("Tu alta está pendiente de que la apruebe un administrador");
        }
        if (!accountStatus.isEnabled(request.role(), request.dni())) {
            throw new AccountUnavailableException("Tu cuenta está desactivada. Contacta con nosotros para recuperarla");
        }
        return new LoginResponse(jwtTokenProvider.createToken(request.dni(), request.role()));
    }

    private Optional<String> findPassword(LoginRequest request) {
        return switch (request.role()) {
            case ADMIN_ROLE -> adminRepository.findByDni(request.dni()).map(Admin::getPassword);
            case DOCTOR_ROLE -> doctorAccessRepository.findByDoctorDni(request.dni()).map(DoctorAccess::getPassword);
            default -> userAccessRepository.findByUserDni(request.dni()).map(UserAccess::getPassword);
        };
    }

    private boolean isApprovedDoctor(String dni) {
        return doctorAccessRepository.findByDoctorDni(dni)
                .map(access -> access.getDoctor().isApproved())
                .orElse(false);
    }
}
