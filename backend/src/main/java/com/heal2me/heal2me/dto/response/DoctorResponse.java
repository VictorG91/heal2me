package com.heal2me.heal2me.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "Datos de un doctor")
public record DoctorResponse(
        Long id,
        String name,
        @JsonProperty("last_name") String lastName,
        String dni,
        LocalDate birthday,
        @JsonProperty("discharge_date") LocalDateTime dischargeDate,
        String phone,
        String email,
        String biography,
        @JsonProperty("medical_reg") Integer medicalReg,
        String photo,
        String province,
        String region,
        Boolean active,
        List<SpecialityResponse> specialities) {
}
