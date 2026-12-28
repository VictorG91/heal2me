package com.heal2me.heal2me.entities;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "speciality")
@Schema(description = "Entidad que representa una especialidad médica")
public class Speciality {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "ID único de la especialidad", example = "1")
    private Long id;

    @Column(name = "name")
    @Schema(description = "Nombre de la especialidad", example = "Cardiología")
    private String name;

    @Column(name = "description")
    @Schema(description = "Descripción detallada de la especialidad", example = "Especialidad médica dedicada al diagnóstico y tratamiento de enfermedades del corazón.")
    private String description;

    @Column(name = "photo")
    @Schema(description = "Descripción detallada de la especialidad", example = "Especialidad médica dedicada al diagnóstico y tratamiento de enfermedades del corazón.")
    private String photo;

}
