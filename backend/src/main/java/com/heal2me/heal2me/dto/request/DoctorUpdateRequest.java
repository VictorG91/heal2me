package com.heal2me.heal2me.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;

@Schema(description = "Datos editables de un doctor. Si no se envían especialidades, se conservan las actuales")
public record DoctorUpdateRequest(
        @NotBlank @Size(max = 50) String name,
        @NotBlank @Size(max = 50) @JsonProperty("last_name") String lastName,
        @NotNull @PastOrPresent LocalDate birthday,
        @NotBlank @Pattern(regexp = "^[67]\\d{8}$", message = "debe ser un móvil de 9 dígitos") String phone,
        @NotBlank @Email @Size(max = 100) String email,
        @NotBlank @Size(max = 250) String biography,
        @NotBlank String photo,
        @NotBlank @Size(max = 100) String province,
        @NotBlank @Size(max = 100) String region,
        List<@Valid SpecialityRequest> specialities) {
}
