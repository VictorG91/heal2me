package com.heal2me.heal2me.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "Cita médica")
public record AppointmentResponse(
        Long id,
        DoctorResponse doctor,
        UserResponse user,
        SpecialityResponse speciality,
        @JsonProperty("appointments_date") LocalDateTime appointmentsDate,
        String status,
        String notes,
        String report,
        @JsonProperty("creation_date") LocalDateTime creationDate) {
}
