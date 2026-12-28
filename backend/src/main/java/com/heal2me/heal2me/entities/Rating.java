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
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "ratings", uniqueConstraints = @UniqueConstraint(columnNames = { "doctor_dni", "user_dni" }))
@Schema(description = "Entidad que representa una valoración hecha por un usuario a un doctor")
public class Rating {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "ID único de la valoración", example = "1")
    private Long id;

    @Column(name = "rating")
    @Schema(description = "Valoración del doctor, en una escala del 1 al 5", example = "4")
    private Integer rating;

    @Column(name = "feedback")
    @Schema(description = "Comentarios adicionales sobre la valoración", example = "Excelente trato y atención.")
    private String feedback;

    @Column(name = "date")
    @Schema(description = "Fecha en que se realizó la valoración", example = "2024-02-06T14:30:00")
    private LocalDateTime date = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_dni", referencedColumnName = "dni")
    @Schema(description = "Doctor al que se le realiza la valoración", example = "12345678A")
    private Doctor doctor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_dni", referencedColumnName = "dni")
    @Schema(description = "Usuario que realiza la valoración", example = "87654321B")
    private User user;

}
