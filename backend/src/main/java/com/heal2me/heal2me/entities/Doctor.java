package com.heal2me.heal2me.entities;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.hibernate.annotations.ColumnDefault;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "doctors")
@Schema(description = "Entidad que representa un doctor en Heal2Me")
public class Doctor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "ID único del doctor", example = "1")
    private Long id;

    @Column(name = "name")
    @Schema(description = "Nombre del doctor", example = "Juan")
    private String name;

    @Column(name = "last_name")
    @Schema(description = "Apellido del doctor", example = "Pérez")
    private String lastName;

    @Column(name = "dni", unique = true)
    @Schema(description = "Documento Nacional de Identidad (DNI) del doctor", example = "12345678A")
    private String dni;

    @Column(name = "birthday")
    @Schema(description = "Fecha de nacimiento del doctor", example = "1985-06-15")
    private LocalDate birthday;

    @Column(name = "discharge_date", nullable = false)
    @Schema(description = "Fecha de alta en el sistema del doctor", example = "2024-02-06T12:30:00")
    private LocalDateTime dischargeDate = LocalDateTime.now();

    @Column(name = "phone")
    @Schema(description = "Número de teléfono del doctor", example = "600123456")
    private String phone;

    @Column(name = "email")
    @Schema(description = "Correo electrónico del doctor", example = "juan.perez@email.com")
    private String email;

    @Column(name = "biography")
    @Schema(description = "Biografía del doctor", example = "Especialista en cardiología con más de 10 años de experiencia.")
    private String biography;

    @Column(name = "medical_reg",  unique = true)
    @Schema(description = "Número de colegiado", example = "987321")
    private Integer medicalReg;

    @Column(name = "photo")
    @Schema(description = "Foto del doctor", example = "url-a-la-imagen.jpg")
    private String photo;

    @Column(name = "province")
    @Schema(description = "Provincia donde se encuentra el doctor", example = "Madrid")
    private String province;

    @Column(name = "region")
    @Schema(description = "Región donde se encuentra el doctor", example = "Comunidad de Madrid")
    private String region;

    @Column(name = "active", nullable = false)
    @Schema(description = "Estado del doctor (activo o inactivo)", example = "true")
    private Boolean active = true;

    // Si el alta se ha aprobado alguna vez; para bloquear después a un doctor se usa active.
    // El valor por defecto deja aprobados a los doctores que ya existían al crearse la columna
    @Column(name = "approved", nullable = false)
    @ColumnDefault("true")
    @Schema(description = "Si un administrador ha aprobado el alta del doctor", example = "true")
    private boolean approved;

    @ManyToMany
    @OrderBy("id")
    @JoinTable(name = "doc_spec", joinColumns = @JoinColumn(name = "doctor_id"), inverseJoinColumns = @JoinColumn(name = "spec_id"))
    @Schema(description = "Especialidades médicas en las que el doctor está especializado", example = "Cardiología, Neurología")
    private Set<Speciality> specialities = new LinkedHashSet<>();

    @OneToMany(mappedBy = "doctor", cascade = CascadeType.ALL)
    @Schema(description = "Lista de citas médicas asociadas al doctor", example = "[{'id': 1, 'appointmentsDate': '2024-02-06T15:30:00', 'status': 'Pendiente'}]")
    private List<Appointment> appointments;

}
