package com.heal2me.heal2me.services;

import static com.heal2me.heal2me.specifications.RatingSpecifications.hasDoctor;
import static com.heal2me.heal2me.specifications.RatingSpecifications.hasUser;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.heal2me.heal2me.dto.request.RatingRequest;
import com.heal2me.heal2me.dto.response.RatingResponse;
import com.heal2me.heal2me.entities.Doctor;
import com.heal2me.heal2me.entities.Rating;
import com.heal2me.heal2me.entities.User;
import com.heal2me.heal2me.exceptions.ConflictException;
import com.heal2me.heal2me.exceptions.ResourceNotFoundException;
import com.heal2me.heal2me.mappers.RatingMapper;
import com.heal2me.heal2me.repositories.DoctorRepository;
import com.heal2me.heal2me.repositories.RatingRepository;
import com.heal2me.heal2me.repositories.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RatingService {

    private final RatingRepository ratingRepository;
    private final UserRepository userRepository;
    private final DoctorRepository doctorRepository;
    private final RatingMapper ratingMapper;

    public List<RatingResponse> getAll() {
        return ratingMapper.toResponseList(ratingRepository.findAll());
    }

    public List<RatingResponse> getAllByDoctor(String doctorDni) {
        return ratingMapper.toResponseList(ratingRepository.findAll(hasDoctor(doctorDni)));
    }

    public List<RatingResponse> getAllByUser(String userDni) {
        return ratingMapper.toResponseList(ratingRepository.findAll(hasUser(userDni)));
    }

    public long countByDoctor(String doctorDni) {
        return ratingRepository.count(hasDoctor(doctorDni));
    }

    public Optional<Double> getAverageByDoctor(String doctorDni) {
        return ratingRepository.findAverageByDoctor(doctorDni);
    }

    public Optional<RatingResponse> getByDoctorAndUser(String doctorDni, String userDni) {
        return ratingRepository.findFirstByDoctorDniAndUserDniOrderByDateDesc(doctorDni, userDni)
                .map(ratingMapper::toResponse);
    }

    @Transactional
    public RatingResponse create(String userDni, String doctorDni, RatingRequest request) {
        User user = userRepository.findByDniIgnoreCase(userDni)
                .orElseThrow(() -> new ResourceNotFoundException("No existe ningún usuario con ese DNI"));
        Doctor doctor = doctorRepository.findByDniIgnoreCase(doctorDni)
                .filter(Doctor::isApproved)
                .orElseThrow(() -> new ResourceNotFoundException("No existe ningún doctor con ese DNI"));
        if (ratingRepository.existsByUserAndDoctor(user, doctor)) {
            throw new ConflictException("El usuario ya ha valorado a este doctor");
        }

        Rating rating = new Rating();
        rating.setUser(user);
        rating.setDoctor(doctor);
        ratingMapper.updateEntity(request, rating);
        return ratingMapper.toResponse(ratingRepository.save(rating));
    }

    @Transactional
    public RatingResponse update(Long id, RatingRequest request) {
        Rating rating = findEntity(id);
        ratingMapper.updateEntity(request, rating);
        return ratingMapper.toResponse(rating);
    }

    @Transactional
    public void delete(Long id) {
        ratingRepository.delete(findEntity(id));
    }

    private Rating findEntity(Long id) {
        return ratingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe la reseña con ID " + id));
    }
}
