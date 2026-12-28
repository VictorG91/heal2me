package com.heal2me.heal2me.controllers;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.heal2me.heal2me.dto.response.SpecialityResponse;
import com.heal2me.heal2me.services.SpecialityService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/specialities")
@RequiredArgsConstructor
@Tag(name = "Controlador de ESPECIALIDADES", description = "Endpoints para la gestión de especialidades en el sistema")
public class SpecialityController {

    private final SpecialityService specialityService;

    @Operation(summary = "Obtener todas las especialidades", description = "Devuelve una lista de todas las especialidades disponibles en el sistema.")
    @GetMapping("/all")
    public List<SpecialityResponse> getAllSpecialities() {
        return specialityService.getAll();
    }

    @Operation(summary = "Obtener informacion especialidad por NOMBRE", description = "Devuelve la información de una especialidad según su nombre.")
    @GetMapping("/{name}")
    public SpecialityResponse getSpecialityByName(@PathVariable String name) {
        return specialityService.getByName(name);
    }
}
