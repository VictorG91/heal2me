package com.heal2me.heal2me.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

@Schema(description = "Datos para registrar un usuario")
public record UserSignUpRequest(
        @NotBlank @Size(max = 50) String name,
        @NotBlank @Size(max = 50) @JsonProperty("last_name") String lastName,
        @NotBlank @Pattern(regexp = "^\\d{8}[A-Za-z]$", message = "debe tener 8 dígitos y una letra") String dni,
        @NotNull @PastOrPresent LocalDate birthday,
        @NotBlank @Pattern(regexp = "^[67]\\d{8}$", message = "debe ser un móvil de 9 dígitos") String phone,
        @NotBlank @Email @Size(max = 100) String email,
        @NotBlank @Size(min = 8, max = 72, message = "debe tener entre 8 y 72 caracteres") String password) {
}
