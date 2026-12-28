package com.heal2me.heal2me.entities;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "users")
@Schema(description = "Entidad que representa un usuario en Heal2Me")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "ID único del usuario", example = "1")
    private Long id;

    @Column(name = "name")
    @Schema(description = "Nombre del usuario", example = "Juan")
    private String name;

    @Column(name = "last_name")
    @Schema(description = "Apellido del usuario", example = "Pérez")
    private String lastName;

    @Column(name = "dni", unique = true)
    @Schema(description = "Documento Nacional de Identidad (DNI) del usuario", example = "12345678A")
    private String dni;

    @Column(name = "birthday")
    @Schema(description = "Fecha de nacimiento del usuario", example = "1990-05-15")
    private LocalDate birthday;

    @Column(name = "discharge_date")
    @Schema(description = "Fecha de alta en el sistema", example = "2024-02-06T12:30:00")
    private LocalDateTime dischargeDate;

    @Column(name = "phone")
    @Schema(description = "Número de teléfono del usuario", example = "600123456")
    private String phone;

    @Column(name = "email")
    @Schema(description = "Correo electrónico del usuario", example = "juan.perez@email.com")
    private String email;

    @Column(name = "active")
    @Schema(description = "Estado del usuario (activo o inactivo)", example = "true")
    private Boolean active;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    @Schema(description = "Lista de citas médicas asociadas al usuario")
    private List<Appointment> appointments;

}
