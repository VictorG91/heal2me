package com.heal2me.heal2me.services;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.heal2me.heal2me.dto.response.SpecialityResponse;
import com.heal2me.heal2me.exceptions.ResourceNotFoundException;
import com.heal2me.heal2me.mappers.SpecialityMapper;
import com.heal2me.heal2me.repositories.SpecialityRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SpecialityService {

    private final SpecialityRepository specialityRepository;
    private final SpecialityMapper specialityMapper;

    public List<SpecialityResponse> getAll() {
        return specialityMapper.toResponseList(specialityRepository.findAll());
    }

    public SpecialityResponse getByName(String name) {
        return specialityRepository.findByNameIgnoreCase(name)
                .map(specialityMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("No existe la especialidad " + name));
    }
}
