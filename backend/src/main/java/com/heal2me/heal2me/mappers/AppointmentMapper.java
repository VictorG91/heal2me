package com.heal2me.heal2me.mappers;

import com.heal2me.heal2me.dto.request.AppointmentUpdateRequest;
import com.heal2me.heal2me.dto.response.AppointmentResponse;
import com.heal2me.heal2me.entities.Appointment;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", uses = { DoctorMapper.class, UserMapper.class, SpecialityMapper.class })
public interface AppointmentMapper {

    AppointmentResponse toResponse(Appointment appointment);

    List<AppointmentResponse> toResponseList(List<Appointment> appointments);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "doctor", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "speciality", ignore = true)
    @Mapping(target = "creationDate", ignore = true)
    // El estado y el informe dependen de quién hace el cambio: ver AppointmentService.update
    @Mapping(target = "report", ignore = true)
    @Mapping(target = "status", ignore = true)
    void updateEntity(AppointmentUpdateRequest request, @MappingTarget Appointment appointment);
}
