package com.heal2me.heal2me.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos de una reseña")
public record RatingRequest(
        @NotNull @Min(1) @Max(5) Integer rating,
        @Size(max = 250) String feedback) {
}
