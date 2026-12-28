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

@Schema(description = "Datos editables de un usuario")
public record UserUpdateRequest(
        @NotBlank @Size(max = 50) String name,
        @NotBlank @Size(max = 50) @JsonProperty("last_name") String lastName,
        @NotNull @PastOrPresent LocalDate birthday,
        @NotBlank @Pattern(regexp = "^[67]\\d{8}$", message = "debe ser un móvil de 9 dígitos") String phone,
        @NotBlank @Email @Size(max = 100) String email) {
}
