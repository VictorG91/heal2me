package com.heal2me.heal2me.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Mensaje informativo")
public record MessageResponse(
        String message) {
}
