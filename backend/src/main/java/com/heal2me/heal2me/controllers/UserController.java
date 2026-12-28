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

import com.heal2me.heal2me.dto.request.UserSignUpRequest;
import com.heal2me.heal2me.dto.request.UserUpdateRequest;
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
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Controlador de USUARIOS", description = "Endpoints para la gestión de usuarios en el sistema")
public class UserController {

    private final UserService userService;
    private final DoctorService doctorService;

    @Operation(summary = "Obtener todos los Usuarios", description = "Devuelve una lista con todos los usuarios registrados en el sistema.")
    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserResponse> getAllUsers() {
        return userService.getAll();
    }

    @Operation(summary = "Obtener todos los Usuarios en Activo", description = "Devuelve una lista de todos los usuarios que están actualmente activos.")
    @GetMapping("/allActive")
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserResponse> getAllUsersActive() {
        return userService.getAllActive();
    }

    @Operation(summary = "Obtener usuario por ID", description = "Devuelve los detalles de un usuario específico por su ID")
    @GetMapping("/id/{id}")
    @PreAuthorize("@access.isUserId(#id)")
    public UserResponse getUserById(@PathVariable Long id) {
        return userService.getById(id);
    }

    @Operation(summary = "Obtener usuario por DNI", description = "Devuelve los detalles de un usuario específico por su DNI")
    @GetMapping("/dni/{dni}")
    @PreAuthorize("@access.isUser(#dni)")
    public UserResponse getUserByDni(@PathVariable String dni) {
        return userService.getByDni(dni);
    }

    @Operation(summary = "Añadir un nuevo usuario", description = "Añade un nuevo usuario con todos los detalles.")
    @PostMapping("/profile/addUser")
    @ResponseStatus(HttpStatus.CREATED)
    public MessageResponse createUser(@RequestBody @Valid UserSignUpRequest request) {
        userService.signUp(request);
        return new MessageResponse("Usuario registrado con éxito");
    }

    @Operation(summary = "Desactivar un usuario por ID", description = "Desactiva a un usuario específico por su ID")
    @PutMapping("/disabled/{id}")
    @PreAuthorize("@access.isUserId(#id) or hasRole('ADMIN')")
    public UserResponse disableUser(@PathVariable Long id) {
        return userService.setActive(id, false);
    }

    @Operation(summary = "Activar un usuario por ID", description = "Activa a un usuario específico por su ID")
    @PutMapping("/enabled/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse enableUser(@PathVariable Long id) {
        return userService.setActive(id, true);
    }

    @Operation(summary = "Actualizar un usuario por ID", description = "Actualiza a un usuario por su ID")
    @PutMapping("/profile/updateUser/{id}")
    @PreAuthorize("@access.isUserId(#id)")
    public UserResponse updateUser(@PathVariable Long id, @RequestBody @Valid UserUpdateRequest request) {
        return userService.update(id, request);
    }

    @Operation(summary = "Buscar un usuario por Nombre, Apellido y DNI", description = "Realiza una búsqueda de usuarios utilizando el nombre, apellido o DNI como criterios de búsqueda.")
    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserResponse> getUsersBySearch(@RequestParam String data) {
        return userService.search(data);
    }

    @Operation(summary = "Obtener lista de Doctores por paciente", description = "Devuelve una lista de Doctores asociados a un paciente específico utilizando su ID.")
    @GetMapping("/doctorsList/{id}")
    @PreAuthorize("@access.isUserId(#id)")
    public List<DoctorResponse> getDoctorsByPatient(@PathVariable Long id) {
        return doctorService.getByPatient(id);
    }

    @Operation(summary = "Buscar Doctores por paciente", description = "Permite buscar Doctores asociados a un paciente específico usando un texto de búsqueda opcional (nombre, especialidad, etc.).")
    @GetMapping("/doctorsSearch/{id}")
    @PreAuthorize("@access.isUserId(#id)")
    public List<DoctorResponse> getDoctorsBySearch(@PathVariable Long id, @RequestParam(required = false) String data) {
        return doctorService.searchByPatient(id, data);
    }

    @Operation(summary = "Obtener el numero de usuarios en la base de datos")
    @GetMapping("/count")
    public long getCountUsers() {
        return userService.count();
    }
}
