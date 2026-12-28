package com.heal2me.heal2me.configs;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.heal2me.heal2me.entities.Admin;
import com.heal2me.heal2me.repositories.AdminRepository;

import lombok.extern.slf4j.Slf4j;

/**
 * Crea al arrancar el administrador indicado en ADMIN_DNI y ADMIN_PASSWORD. No hay otra forma de darlo de alta.
 * Si ya existe no se toca, así que cambiar la variable no cambia su contraseña.
 */
@Slf4j
@Component
public class AdminInitializer implements ApplicationRunner {

    private static final int MIN_PASSWORD_LENGTH = 12;

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;
    private final String dni;
    private final String password;

    public AdminInitializer(AdminRepository adminRepository, PasswordEncoder passwordEncoder,
            @Value("${app.admin.dni:}") String dni, @Value("${app.admin.password:}") String password) {
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
        this.dni = dni.trim();
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (dni.isEmpty()) {
            if (adminRepository.count() == 0) {
                log.warn("No hay ningún administrador: define ADMIN_DNI y ADMIN_PASSWORD para poder aprobar doctores");
            }
            return;
        }
        if (adminRepository.existsByDni(dni)) {
            return;
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalStateException(
                    "ADMIN_PASSWORD debe tener al menos " + MIN_PASSWORD_LENGTH + " caracteres");
        }
        Admin admin = new Admin();
        admin.setDni(dni);
        admin.setPassword(passwordEncoder.encode(password));
        adminRepository.save(admin);
        log.info("Administrador creado");
    }
}
