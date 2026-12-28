package com.heal2me.heal2me.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.heal2me.heal2me.entities.AppointmentStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

@Schema(description = "Datos editables de una cita. Si no se envía estado, se conserva el actual. El informe solo lo cambia el doctor, y el paciente solo puede pasar el estado a canceled")
public record AppointmentUpdateRequest(
        @NotNull @JsonProperty("appointments_date") LocalDateTime appointmentsDate,
        @Pattern(regexp = AppointmentStatus.PENDING + "|" + AppointmentStatus.CONFIRMED + "|"
                + AppointmentStatus.CANCELED + "|" + AppointmentStatus.COMPLETED) String status,
        @Size(max = 250) String notes,
        String report) {
}
