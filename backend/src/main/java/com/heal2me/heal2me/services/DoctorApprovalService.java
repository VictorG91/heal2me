package com.heal2me.heal2me.services;

import static com.heal2me.heal2me.specifications.DoctorSpecifications.isApproved;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.heal2me.heal2me.dto.response.DoctorResponse;
import com.heal2me.heal2me.entities.Doctor;
import com.heal2me.heal2me.exceptions.ConflictException;
import com.heal2me.heal2me.exceptions.ResourceNotFoundException;
import com.heal2me.heal2me.mappers.DoctorMapper;
import com.heal2me.heal2me.repositories.DoctorAccessRepository;
import com.heal2me.heal2me.repositories.DoctorRepository;

import lombok.RequiredArgsConstructor;

/** Altas de doctores que debe revisar un administrador. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DoctorApprovalService {

    private final DoctorRepository doctorRepository;
    private final DoctorAccessRepository doctorAccessRepository;
    private final DoctorMapper doctorMapper;

    public List<DoctorResponse> getPending() {
        return doctorMapper.toResponseList(
                doctorRepository.findAll(Specification.not(isApproved()), Sort.by("dischargeDate")));
    }

    @Transactional
    public DoctorResponse approve(Long id) {
        Doctor doctor = lockDoctor(id);
        doctor.setApproved(true);
        return doctorMapper.toResponse(doctor);
    }

    @Transactional
    public void reject(Long id) {
        Doctor doctor = lockDoctor(id);
        if (doctor.isApproved()) {
            throw new ConflictException("El doctor ya está aprobado");
        }
        doctorAccessRepository.findByDoctorDni(doctor.getDni()).ifPresent(doctorAccessRepository::delete);
        doctorRepository.delete(doctor);
    }

    /** Bloquea al doctor para que no se pueda aprobar y rechazar a la vez: rechazar lo borra. */
    private Doctor lockDoctor(Long id) {
        return doctorRepository.findWithLockById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe el doctor con ID " + id));
    }
}
