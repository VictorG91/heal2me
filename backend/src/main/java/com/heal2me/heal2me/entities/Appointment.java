package com.heal2me.heal2me.entities;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "appointments")
@Schema(description = "Entidad que representa una cita médica en Heal2Me")
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "ID único de la cita médica", example = "1")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_dni", referencedColumnName = "dni")
    @Schema(description = "Doctor asignado a la cita médica, identificado por su DNI", example = "12345678A")
    private Doctor doctor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_dni", referencedColumnName = "dni")
    @Schema(description = "Usuario que solicita la cita médica, identificado por su DNI", example = "12345678A")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "speciality_id")
    @Schema(description = "Especialidad médica asociada a la cita", example = "Cardiología")
    private Speciality speciality;

    @Column(name = "appointments_date")
    @Schema(description = "Fecha y hora de la cita médica", example = "2024-02-06T15:30:00")
    private LocalDateTime appointmentsDate;

    @Column(name = "status")
    @Schema(description = "Estado de la cita (e.g., pendiente, realizada, cancelada)", example = "Pendiente")
    private String status;

    @Column(name = "notes")
    @Schema(description = "Motivo de la cita médica", example = "El paciente presenta síntomas leves de fiebre.")
    private String notes;

    @Column(name = "report")
    @Schema(description = "Informe médico", example = "El paciente viene a consulta porque acusa dolor en cervicales.")
    private String report;

    @Column(name = "creation_date")
    @Schema(description = "Fecha y hora en que la cita fue creada", example = "2024-02-06T12:30:00")
    private LocalDateTime creationDate = LocalDateTime.now();

}
