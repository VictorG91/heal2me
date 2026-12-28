package com.heal2me.heal2me.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Credenciales de acceso")
public record LoginRequest(
        @NotBlank @Size(max = 20) String dni,
        @NotBlank String password,
        @NotNull @Pattern(regexp = "user|doctor|admin") String role) {
}
