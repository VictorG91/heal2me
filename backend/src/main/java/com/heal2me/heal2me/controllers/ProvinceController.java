package com.heal2me.heal2me.controllers;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.heal2me.heal2me.dto.response.ProvinceResponse;
import com.heal2me.heal2me.services.LocationService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/provinces")
@RequiredArgsConstructor
@Tag(name = "Controlador de PROVINCIAS")
public class ProvinceController {

    private final LocationService locationService;

    @Operation(summary = "Obtener provincias por comunidad autónoma", description = "Devuelve una lista de provincias segun su comunidad autónoma")
    @GetMapping("/byRegion")
    public List<ProvinceResponse> getProvinces(@RequestParam Long regionId) {
        return locationService.getProvincesByRegion(regionId);
    }
}
