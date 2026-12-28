package com.heal2me.heal2me.services;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.heal2me.heal2me.dto.response.ProvinceResponse;
import com.heal2me.heal2me.dto.response.RegionResponse;
import com.heal2me.heal2me.mappers.LocationMapper;
import com.heal2me.heal2me.repositories.ProvinceRepository;
import com.heal2me.heal2me.repositories.RegionRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LocationService {

    private final RegionRepository regionRepository;
    private final ProvinceRepository provinceRepository;
    private final LocationMapper locationMapper;

    public List<RegionResponse> getRegions() {
        return locationMapper.toRegionResponseList(regionRepository.findAll());
    }

    public List<ProvinceResponse> getProvincesByRegion(Long regionId) {
        return locationMapper.toProvinceResponseList(provinceRepository.findByRegionId(regionId));
    }
}
