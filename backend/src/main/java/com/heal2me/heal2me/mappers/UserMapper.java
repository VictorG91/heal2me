package com.heal2me.heal2me.mappers;

import com.heal2me.heal2me.dto.request.UserSignUpRequest;
import com.heal2me.heal2me.dto.request.UserUpdateRequest;
import com.heal2me.heal2me.dto.response.UserResponse;
import com.heal2me.heal2me.entities.User;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserResponse toResponse(User user);

    List<UserResponse> toResponseList(List<User> users);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "appointments", ignore = true)
    @Mapping(target = "active", constant = "true")
    @Mapping(target = "dischargeDate", expression = "java(java.time.LocalDateTime.now())")
    User toEntity(UserSignUpRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "dni", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "dischargeDate", ignore = true)
    @Mapping(target = "appointments", ignore = true)
    void updateEntity(UserUpdateRequest request, @MappingTarget User user);
}
