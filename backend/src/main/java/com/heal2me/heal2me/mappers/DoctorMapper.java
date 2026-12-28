package com.heal2me.heal2me.mappers;

import com.heal2me.heal2me.dto.request.DoctorSignUpRequest;
import com.heal2me.heal2me.dto.request.DoctorUpdateRequest;
import com.heal2me.heal2me.dto.response.DoctorResponse;
import com.heal2me.heal2me.entities.Doctor;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", uses = SpecialityMapper.class)
public interface DoctorMapper {

    DoctorResponse toResponse(Doctor doctor);

    List<DoctorResponse> toResponseList(List<Doctor> doctors);

    // Las especialidades las resuelve DoctorService contra la base de datos
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "appointments", ignore = true)
    @Mapping(target = "specialities", ignore = true)
    @Mapping(target = "active", constant = "true")
    @Mapping(target = "approved", constant = "false")
    @Mapping(target = "dischargeDate", expression = "java(java.time.LocalDateTime.now())")
    Doctor toEntity(DoctorSignUpRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "dni", ignore = true)
    @Mapping(target = "medicalReg", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "approved", ignore = true)
    @Mapping(target = "dischargeDate", ignore = true)
    @Mapping(target = "appointments", ignore = true)
    @Mapping(target = "specialities", ignore = true)
    void updateEntity(DoctorUpdateRequest request, @MappingTarget Doctor doctor);
}
