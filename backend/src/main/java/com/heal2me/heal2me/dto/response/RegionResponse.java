package com.heal2me.heal2me.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Comunidad autónoma")
public record RegionResponse(
        Long id,
        String nombre) {
}
