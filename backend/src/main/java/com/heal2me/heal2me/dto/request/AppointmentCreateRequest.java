package com.heal2me.heal2me.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

@Schema(description = "Datos para solicitar una cita")
public record AppointmentCreateRequest(
        @NotNull @JsonProperty("appointments_date") LocalDateTime appointmentsDate,
        @Size(max = 250) String notes) {
}
