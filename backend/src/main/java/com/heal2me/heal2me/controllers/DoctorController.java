package com.heal2me.heal2me.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.heal2me.heal2me.dto.request.DoctorSignUpRequest;
import com.heal2me.heal2me.dto.request.DoctorUpdateRequest;
import com.heal2me.heal2me.dto.response.DoctorResponse;
import com.heal2me.heal2me.dto.response.MessageResponse;
import com.heal2me.heal2me.dto.response.UserResponse;
import com.heal2me.heal2me.services.DoctorService;
import com.heal2me.heal2me.services.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/doctors")
@RequiredArgsConstructor
@Tag(name = "Controlador de DOCTORES")
public class DoctorController {

    private final DoctorService doctorService;
    private final UserService userService;

    @Operation(summary = "Obtener todos los doctores", description = "Devuelve una lista con todos los doctores registrados en el sistema.")
    @GetMapping("/all")
    public List<DoctorResponse> getAllDoctors() {
        return doctorService.getAll();
    }

    @Operation(summary = "Obtener todos los doctores en Activo", description = "Devuelve una lista con todos los doctores que están actualmente en activo.")
    @GetMapping("/allEnable")
    public List<DoctorResponse> getAllDoctorsEnable() {
        return doctorService.getAllActive();
    }

    @Operation(summary = "Obtener todos los doctores por Comunidad Autónoma", description = "Devuelve una lista con todos los doctores de una determinada Comunidad Autónoma.")
    @GetMapping("/region")
    public List<DoctorResponse> getDoctorByRegion(@RequestParam String region) {
        return doctorService.getByRegion(region);
    }

    @Operation(summary = "Obtener todos los doctores por Provincia", description = "Devuelve una lista con todos los doctores de una determinada Provincia.")
    @GetMapping("/province")
    public List<DoctorResponse> getDoctorByProvince(@RequestParam String province) {
        return doctorService.getByProvince(province);
    }

    @Operation(summary = "Obtener doctor por DNI", description = "Devuelve un doctor según su DNI.")
    @GetMapping("/dni/{dni}")
    public DoctorResponse getDoctorByDni(@PathVariable String dni) {
        return doctorService.getByDni(dni);
    }

    @Operation(summary = "Obtener doctor por ID", description = "Devuelve un doctor según su ID.")
    @GetMapping("/id/{id}")
    public DoctorResponse getDoctorById(@PathVariable Long id) {
        return doctorService.getById(id);
    }

    @Operation(summary = "Desactivar doctor por ID", description = "Este endpoint desactiva un doctor según su ID. Cambia el estado del doctor a inactivo.")
    @PutMapping("/disabled/{id}")
    @PreAuthorize("@access.isDoctorId(#id) or hasRole('ADMIN')")
    public DoctorResponse disableDoctor(@PathVariable Long id) {
        return doctorService.setActive(id, false);
    }

    @Operation(summary = "Activar doctor por ID", description = "Este endpoint activa un doctor según su ID. Cambia el estado del doctor a activo.")
    @PutMapping("/enabled/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public DoctorResponse enableDoctor(@PathVariable Long id) {
        return doctorService.setActive(id, true);
    }

    @Operation(summary = "Dar de alta a un doctor", description = "Este endpoint permite registrar un nuevo doctor en el sistema. Queda pendiente hasta que lo apruebe un administrador.")
    @PostMapping("/profile/addDoctor")
    @ResponseStatus(HttpStatus.CREATED)
    public MessageResponse createDoctor(@RequestBody @Valid DoctorSignUpRequest request) {
        doctorService.signUp(request);
        return new MessageResponse("Doctor registrado, pendiente de aprobación");
    }

    @Operation(summary = "Actualizar un doctor por ID", description = "Este endpoint permite actualizar la información de un doctor en base a su ID.")
    @PutMapping("/profile/updateDoctor/{id}")
    @PreAuthorize("@access.isDoctorId(#id)")
    public DoctorResponse updateDoctor(@PathVariable Long id, @RequestBody @Valid DoctorUpdateRequest request) {
        return doctorService.update(id, request);
    }

    @Operation(summary = "Obtener doctores por Especialidad y Comunidad Autónoma", description = "Este endpoint devuelve una lista de doctores según la especialidad médica y la comunidad autónoma proporcionadas como parámetros de búsqueda.")
    @GetMapping("/search-spec-reg")
    public List<DoctorResponse> getDoctorsBySpecialityAndRegion(@RequestParam String speciality,
            @RequestParam String region) {
        return doctorService.getBySpecialityAndRegion(speciality, region);
    }

    @Operation(summary = "Obtener doctores por Especialidad", description = "Este endpoint devuelve una lista de doctores según la especialidad médica proporcionada como parámetro de búsqueda.")
    @GetMapping("/search-speciality")
    public List<DoctorResponse> getDoctorsBySpeciality(@RequestParam String speciality) {
        return doctorService.getBySpeciality(speciality);
    }

    @Operation(summary = "Obtener doctores por Buscador de Nombre, Apellido, Provincia, Comunidad Autónoma y Especialidad", description = "Este endpoint permite buscar doctores según varios criterios como nombre, apellido, provincia, comunidad autónoma y especialidad médica.")
    @GetMapping("/search")
    public List<DoctorResponse> getDoctorsBySearch(@RequestParam String data) {
        return doctorService.search(data);
    }

    @Operation(summary = "Obtener doctores por Buscador de Provincia y Comunidad Autónoma", description = "Este endpoint permite buscar doctores según localidad (provincia y comunidad autónoma).")
    @GetMapping("/searchByLocation")
    public List<DoctorResponse> getDoctorsByProvinceAndRegion(@RequestParam String data) {
        return doctorService.searchByLocation(data);
    }

    @Operation(summary = "Obtener lista de pacientes por ID de doctor", description = "Este endpoint devuelve la lista de pacientes asociados a un doctor mediante su ID.")
    @GetMapping("/patientsList/{id}")
    @PreAuthorize("@access.isDoctorId(#id)")
    public List<UserResponse> getPatients(@PathVariable Long id) {
        return userService.getPatientsByDoctor(id);
    }

    @Operation(summary = "Buscar pacientes asociados a un doctor por ID", description = "Este endpoint permite buscar pacientes asociados a un doctor mediante su ID y un criterio de búsqueda opcional (nombre, apellido o DNI).")
    @GetMapping("/patientsSearch/{id}")
    @PreAuthorize("@access.isDoctorId(#id)")
    public List<UserResponse> getPatientsBySearch(@PathVariable Long id, @RequestParam(required = false) String data) {
        return userService.searchPatientsByDoctor(id, data);
    }

    @Operation(summary = "Obtener el numero de doctores en la base de datos")
    @GetMapping("/count")
    public long getCountDoctors() {
        return doctorService.count();
    }
}
