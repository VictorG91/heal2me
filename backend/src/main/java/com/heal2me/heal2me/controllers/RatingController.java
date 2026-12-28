package com.heal2me.heal2me.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.heal2me.heal2me.dto.request.RatingRequest;
import com.heal2me.heal2me.dto.response.RatingResponse;
import com.heal2me.heal2me.services.RatingService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/ratings")
@RequiredArgsConstructor
@Tag(name = "Controlador de RESEÑAS", description = "Endpoints para la gestión de reseñas en el sistema")
public class RatingController {

    private final RatingService ratingService;

    @Operation(summary = "Obtener todas las reseñas")
    @GetMapping("/all")
    public List<RatingResponse> getAllRatings() {
        return ratingService.getAll();
    }

    @Operation(summary = "Obtener el numero de reseñas de un Doctor por DNI")
    @GetMapping("/countByDoctor/{dni}")
    public long getCountByDoctor(@PathVariable String dni) {
        return ratingService.countByDoctor(dni);
    }

    @Operation(summary = "Obtener las reseñas que ha recibido un Doctor por DNI", description = "Devuelve una lista de todas las reseñas que un doctor ha recibido, identificadas por su DNI.")
    @GetMapping("/by-doctor/{dni}")
    public List<RatingResponse> getAllRatingByDoctor(@PathVariable String dni) {
        return ratingService.getAllByDoctor(dni);
    }

    @Operation(summary = "Obtener las reseñas que ha realizado un Usuario por DNI", description = "Devuelve una lista de todas las reseñas realizadas por un usuario, identificadas por su DNI.")
    @GetMapping("/by-user/{dni}")
    @PreAuthorize("@access.isUser(#dni)")
    public List<RatingResponse> getAllRatingByUser(@PathVariable String dni) {
        return ratingService.getAllByUser(dni);
    }

    @Operation(summary = "Obtener la media de valoracion de un Doctor por DNI", description = "Devuelve la media de las valoraciones que ha recibido un doctor, identificado por su DNI. Si aún no tiene ninguna, devuelve 204.")
    @GetMapping("/avg-doctor/{dni}")
    public ResponseEntity<Double> getAverageByDoctor(@PathVariable String dni) {
        return ratingService.getAverageByDoctor(dni)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @Operation(summary = "Obtener la reseña de un Usuario a un Doctor", description = "Devuelve 204 si el usuario aún no ha valorado al doctor.")
    @GetMapping("/byUserDoctor")
    @PreAuthorize("@access.isUser(#userDni)")
    public ResponseEntity<RatingResponse> getRatingByDoctorDniAndUserDni(@RequestParam String doctorDni,
            @RequestParam String userDni) {
        return ratingService.getByDoctorAndUser(doctorDni, userDni)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @Operation(summary = "Añadir una reseña nueva", description = "Crea una nueva reseña asociada a un usuario y un doctor mediante sus DNIs.")
    @PostMapping("/addRating")
    @PreAuthorize("@access.isUser(#dniUser)")
    @ResponseStatus(HttpStatus.CREATED)
    public RatingResponse addRating(@RequestParam String dniUser, @RequestParam String dniDoctor,
            @RequestBody @Valid RatingRequest request) {
        return ratingService.create(dniUser, dniDoctor, request);
    }

    @Operation(summary = "Actualizar la reseña por ID", description = "Permite actualizar una reseña existente utilizando su ID.")
    @PutMapping("/updateRating/{id}")
    @PreAuthorize("@access.ownsRating(#id)")
    public RatingResponse updateRating(@PathVariable Long id, @RequestBody @Valid RatingRequest request) {
        return ratingService.update(id, request);
    }

    @Operation(summary = "Borrar la reseña por ID", description = "Elimina una reseña de la base de datos usando su ID.")
    @DeleteMapping("/deleteRating/{id}")
    @PreAuthorize("@access.ownsRating(#id)")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRating(@PathVariable Long id) {
        ratingService.delete(id);
    }
}
