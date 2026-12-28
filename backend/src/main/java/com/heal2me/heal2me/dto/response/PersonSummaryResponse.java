package com.heal2me.heal2me.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos mínimos de una persona, sin información sensible")
public record PersonSummaryResponse(
        Long id,
        String name,
        @JsonProperty("last_name") String lastName) {
}
