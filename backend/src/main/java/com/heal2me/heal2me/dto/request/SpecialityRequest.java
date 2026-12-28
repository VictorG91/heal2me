package com.heal2me.heal2me.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Referencia a una especialidad existente")
public record SpecialityRequest(
        @NotNull Long id) {
}
