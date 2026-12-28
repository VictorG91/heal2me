package com.heal2me.heal2me.mappers;

import com.heal2me.heal2me.dto.response.SpecialityResponse;
import com.heal2me.heal2me.entities.Speciality;
import java.util.Collection;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SpecialityMapper {

    SpecialityResponse toResponse(Speciality speciality);

    List<SpecialityResponse> toResponseList(Collection<Speciality> specialities);
}
