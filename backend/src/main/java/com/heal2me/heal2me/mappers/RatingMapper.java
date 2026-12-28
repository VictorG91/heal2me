package com.heal2me.heal2me.mappers;

import com.heal2me.heal2me.dto.request.RatingRequest;
import com.heal2me.heal2me.dto.response.PersonSummaryResponse;
import com.heal2me.heal2me.dto.response.RatingResponse;
import com.heal2me.heal2me.entities.Doctor;
import com.heal2me.heal2me.entities.Rating;
import com.heal2me.heal2me.entities.User;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface RatingMapper {

    RatingResponse toResponse(Rating rating);

    List<RatingResponse> toResponseList(List<Rating> ratings);

    PersonSummaryResponse toSummary(Doctor doctor);

    PersonSummaryResponse toSummary(User user);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "doctor", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "date", expression = "java(java.time.LocalDateTime.now())")
    void updateEntity(RatingRequest request, @MappingTarget Rating rating);
}
