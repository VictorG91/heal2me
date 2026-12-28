package com.heal2me.heal2me.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.heal2me.heal2me.dto.response.DoctorResponse;
import com.heal2me.heal2me.services.DoctorApprovalService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
@Tag(name = "Controlador de ADMINISTRACIÓN")
public class AdminController {

    private final DoctorApprovalService doctorApprovalService;

    @Operation(summary = "Obtener las altas pendientes", description = "Devuelve los doctores registrados que aún no ha aprobado un administrador, del más antiguo al más reciente.")
    @GetMapping("/doctors/pending")
    public List<DoctorResponse> getPendingDoctors() {
        return doctorApprovalService.getPending();
    }

    @Operation(summary = "Aprobar un doctor", description = "Desde ese momento el doctor puede iniciar sesión y aparece en las búsquedas.")
    @PutMapping("/doctors/{id}/approve")
    public DoctorResponse approveDoctor(@PathVariable Long id) {
        return doctorApprovalService.approve(id);
    }

    @Operation(summary = "Rechazar un alta pendiente", description = "Borra la solicitud, así que el doctor puede volver a registrarse. No se puede usar con doctores ya aprobados.")
    @DeleteMapping("/doctors/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void rejectDoctor(@PathVariable Long id) {
        doctorApprovalService.reject(id);
    }
}
