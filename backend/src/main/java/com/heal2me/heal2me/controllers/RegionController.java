package com.heal2me.heal2me.controllers;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.heal2me.heal2me.dto.response.RegionResponse;
import com.heal2me.heal2me.services.LocationService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/regions")
@RequiredArgsConstructor
@Tag(name = "Controlador para CCAA")
public class RegionController {

    private final LocationService locationService;

    @Operation(summary = "Obtener todas las ccaa", description = "Devuelve una lista de todas las ccaa")
    @GetMapping("/all")
    public List<RegionResponse> getRegions() {
        return locationService.getRegions();
    }
}
