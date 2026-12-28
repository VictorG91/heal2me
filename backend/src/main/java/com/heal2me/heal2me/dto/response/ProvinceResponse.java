package com.heal2me.heal2me.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Provincia y la comunidad autónoma a la que pertenece")
public record ProvinceResponse(
        Long id,
        String nombre,
        RegionResponse region) {
}
