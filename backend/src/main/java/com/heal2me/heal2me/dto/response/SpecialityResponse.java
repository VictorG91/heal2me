package com.heal2me.heal2me.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Especialidad médica")
public record SpecialityResponse(
        Long id,
        String name,
        String description,
        String photo) {
}
