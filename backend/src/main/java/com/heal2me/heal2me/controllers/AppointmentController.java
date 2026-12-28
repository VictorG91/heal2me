package com.heal2me.heal2me.controllers;

import java.time.LocalDate;
import java.time.LocalTime;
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

import com.heal2me.heal2me.dto.request.AppointmentCreateRequest;
import com.heal2me.heal2me.dto.request.AppointmentUpdateRequest;
import com.heal2me.heal2me.dto.response.AppointmentResponse;
import com.heal2me.heal2me.services.AppointmentService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
@Tag(name = "Controlador de CITAS", description = "Endpoints para la gestión de citas en el sistema")
public class AppointmentController {

    private final AppointmentService appointmentService;

    @Operation(summary = "Obtener citas de un doctor por DNI", description = "Devuelve una lista con todas las citas asociadas a un doctor identificado por su DNI.")
    @GetMapping("/by-doctor/{dni}")
    @PreAuthorize("@access.isDoctor(#dni)")
    public List<AppointmentResponse> getAllAppointmentsByDoctor(@PathVariable String dni) {
        return appointmentService.getAllByDoctor(dni);
    }

    @Operation(summary = "Obtener citas de un usuario por DNI", description = "Devuelve una lista con todas las citas asociadas a un usuario identificado por su DNI.")
    @GetMapping("/by-user/{dni}")
    @PreAuthorize("@access.isUser(#dni)")
    public List<AppointmentResponse> getAllAppointmentsByUser(@PathVariable String dni) {
        return appointmentService.getAllByUser(dni);
    }

    @Operation(summary = "Obtener citas por estado", description = "Devuelve una lista de citas con el estado especificado.")
    @GetMapping("/by-status/{status}")
    @PreAuthorize("denyAll()") // devuelve informes médicos de todos los pacientes: ni el administrador debe verlos
    public List<AppointmentResponse> getAllByStatus(@PathVariable String status) {
        return appointmentService.getAllByStatus(status);
    }

    @Operation(summary = "Obtener citas por estado y usuario", description = "Devuelve una lista con todas las citas asociadas a un usuario y con el estado especificado.")
    @GetMapping("/by-user/status/{status}/{dni}")
    @PreAuthorize("@access.isUser(#dni)")
    public List<AppointmentResponse> getAllByStatusAndUser(@PathVariable String status, @PathVariable String dni) {
        return appointmentService.getAllByStatusAndUser(status, dni);
    }

    @Operation(summary = "Obtener citas futuras de un doctor", description = "Devuelve una lista con todas las citas futuras de un doctor identificado por su DNI.")
    @GetMapping("/by-doctor/future-date/{dni}")
    @PreAuthorize("@access.isDoctor(#dni)")
    public List<AppointmentResponse> getAllByDoctorAndFutureAppointments(@PathVariable String dni) {
        return appointmentService.getFutureByDoctor(dni);
    }

    @Operation(summary = "Obtener citas pasadas de un doctor", description = "Devuelve una lista con todas las citas pasadas de un doctor identificado por su DNI.")
    @GetMapping("/by-doctor/past-date/{dni}")
    @PreAuthorize("@access.isDoctor(#dni)")
    public List<AppointmentResponse> getAllByDoctorAndPastAppointments(@PathVariable String dni) {
        return appointmentService.getPastByDoctor(dni);
    }

    @Operation(summary = "Obtener citas futuras de un usuario", description = "Devuelve una lista con todas las citas futuras de un usuario identificado por su DNI.")
    @GetMapping("/by-user/future-date/{dni}")
    @PreAuthorize("@access.isUser(#dni)")
    public List<AppointmentResponse> getAllByUserAndFutureAppointments(@PathVariable String dni) {
        return appointmentService.getFutureByUser(dni);
    }

    @Operation(summary = "Obtener citas pasadas de un usuario", description = "Devuelve una lista con todas las citas pasadas de un usuario identificado por su DNI.")
    @GetMapping("/by-user/past-date/{dni}")
    @PreAuthorize("@access.isUser(#dni)")
    public List<AppointmentResponse> getAllByUserAndPastAppointments(@PathVariable String dni) {
        return appointmentService.getPastByUser(dni);
    }

    @Operation(summary = "Obtener citas futuras de un doctor y usuario", description = "Devuelve una lista con todas las citas futuras de un doctor y un usuario identificados por sus DNIs.")
    @GetMapping("/by-doctor-user/future-date/{dniDoctor}/{dniUser}")
    @PreAuthorize("@access.isDoctor(#dniDoctor) or @access.isUser(#dniUser)")
    public List<AppointmentResponse> getAllByDoctorAndUserAndFutureAppointments(@PathVariable String dniDoctor,
            @PathVariable String dniUser) {
        return appointmentService.getFutureByDoctorAndUser(dniDoctor, dniUser);
    }

    @Operation(summary = "Obtener citas pasadas de un doctor y usuario", description = "Devuelve una lista con todas las citas pasadas de un doctor y un usuario identificados por sus DNIs.")
    @GetMapping("/by-doctor-user/past-date/{dniDoctor}/{dniUser}")
    @PreAuthorize("@access.isDoctor(#dniDoctor) or @access.isUser(#dniUser)")
    public List<AppointmentResponse> getAllByDoctorAndUserAndPastAppointments(@PathVariable String dniDoctor,
            @PathVariable String dniUser) {
        return appointmentService.getPastByDoctorAndUser(dniDoctor, dniUser);
    }

    @Operation(summary = "Recibir citas de hoy", description = "Recibe todas las citas que tiene el doctor en ese dia.")
    @GetMapping("/today/{doctorDni}")
    @PreAuthorize("@access.isDoctor(#doctorDni)")
    public List<AppointmentResponse> getTodayAppointments(@PathVariable String doctorDni) {
        return appointmentService.getTodayByDoctor(doctorDni);
    }

    @Operation(summary = "Recibir citas posteriores a hoy", description = "Recibe todas las citas que tiene el doctor posteriores al dia de hoy.")
    @GetMapping("/future/{doctorDni}")
    @PreAuthorize("@access.isDoctor(#doctorDni)")
    public List<AppointmentResponse> getFutureAppointments(@PathVariable String doctorDni) {
        return appointmentService.getAfterTodayByDoctor(doctorDni);
    }

    @Operation(summary = "Obtener las horas ocupadas de un doctor", description = "Devuelve solo las horas a las que el doctor ya tiene una cita ese día, sin datos de los pacientes.")
    @GetMapping("/busy-hours/{doctorId}")
    public List<LocalTime> getBusyHours(@PathVariable Long doctorId, @RequestParam LocalDate date) {
        return appointmentService.getBusyHours(doctorId, date);
    }

    @Operation(summary = "Obtener el numero de citas en la base de datos")
    @GetMapping("/count")
    public long getCountAppointments() {
        return appointmentService.count();
    }

    @Operation(summary = "Crear una nueva cita", description = "Crea una nueva cita para un usuario y un doctor especificados, asociando una especialidad.")
    @PostMapping("/profile/addAppointment")
    @PreAuthorize("@access.canCreateAppointment(#userDni, #doctorDni)")
    @ResponseStatus(HttpStatus.CREATED)
    public AppointmentResponse createAppointment(@RequestParam String userDni, @RequestParam String doctorDni,
            @RequestParam Long specialityId, @RequestBody @Valid AppointmentCreateRequest request) {
        return appointmentService.create(userDni, doctorDni, specialityId, request);
    }

    @Operation(summary = "Actualizar citas por idCita", description = "Actualiza una cita existente en el sistema mediante su ID.")
    @PutMapping("/profile/updateAppointment/{id}")
    @PreAuthorize("@access.ownsAppointment(#id)")
    public AppointmentResponse updateAppointment(@PathVariable Long id,
            @RequestBody @Valid AppointmentUpdateRequest request) {
        return appointmentService.update(id, request);
    }

    @Operation(summary = "Cancelar una cita", description = "Marca la cita como cancelada y libera su hora. La cita no se borra.")
    @PutMapping("/profile/cancelAppointment/{id}")
    @PreAuthorize("@access.ownsAppointment(#id)")
    public AppointmentResponse cancelAppointment(@PathVariable Long id) {
        return appointmentService.cancel(id);
    }
}
