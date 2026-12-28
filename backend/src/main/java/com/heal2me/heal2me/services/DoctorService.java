package com.heal2me.heal2me.services;

import static com.heal2me.heal2me.specifications.DoctorSpecifications.attends;
import static com.heal2me.heal2me.specifications.DoctorSpecifications.hasProvince;
import static com.heal2me.heal2me.specifications.DoctorSpecifications.hasRegion;
import static com.heal2me.heal2me.specifications.DoctorSpecifications.hasSpeciality;
import static com.heal2me.heal2me.specifications.DoctorSpecifications.isActive;
import static com.heal2me.heal2me.specifications.DoctorSpecifications.isApproved;
import static com.heal2me.heal2me.specifications.DoctorSpecifications.locationContains;
import static com.heal2me.heal2me.specifications.DoctorSpecifications.nameContains;
import static com.heal2me.heal2me.specifications.DoctorSpecifications.specialityContains;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.heal2me.heal2me.dto.request.DoctorSignUpRequest;
import com.heal2me.heal2me.dto.request.DoctorUpdateRequest;
import com.heal2me.heal2me.dto.request.SpecialityRequest;
import com.heal2me.heal2me.dto.response.DoctorResponse;
import com.heal2me.heal2me.entities.Doctor;
import com.heal2me.heal2me.entities.DoctorAccess;
import com.heal2me.heal2me.entities.Speciality;
import com.heal2me.heal2me.exceptions.ConflictException;
import com.heal2me.heal2me.exceptions.ResourceNotFoundException;
import com.heal2me.heal2me.mappers.DoctorMapper;
import com.heal2me.heal2me.repositories.DoctorAccessRepository;
import com.heal2me.heal2me.repositories.DoctorRepository;
import com.heal2me.heal2me.repositories.SpecialityRepository;

import lombok.RequiredArgsConstructor;

/** Los doctores pendientes de aprobar no existen para este servicio: los gestiona {@link DoctorApprovalService}. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DoctorService {

    private static final String DOCTOR_ROLE = "doctor";

    private final DoctorRepository doctorRepository;
    private final DoctorAccessRepository doctorAccessRepository;
    private final SpecialityRepository specialityRepository;
    private final PasswordEncoder passwordEncoder;
    private final DoctorMapper doctorMapper;

    public List<DoctorResponse> getAll() {
        return find(isApproved());
    }

    public List<DoctorResponse> getAllActive() {
        return find(isActive());
    }

    public List<DoctorResponse> getByRegion(String region) {
        return find(isActive().and(hasRegion(region)));
    }

    public List<DoctorResponse> getByProvince(String province) {
        return find(isActive().and(hasProvince(province)));
    }

    public List<DoctorResponse> getBySpeciality(String speciality) {
        return find(isActive().and(hasSpeciality(speciality)));
    }

    public List<DoctorResponse> getBySpecialityAndRegion(String speciality, String region) {
        return find(isActive().and(hasSpeciality(speciality)).and(hasRegion(region)));
    }

    /** Busca por nombre, apellidos, localidad o especialidad. */
    public List<DoctorResponse> search(String text) {
        return find(isActive()
                .and(nameContains(text).or(locationContains(text)).or(specialityContains(text))));
    }

    public List<DoctorResponse> searchByLocation(String text) {
        return find(isActive().and(locationContains(text)));
    }

    public List<DoctorResponse> getByPatient(Long userId) {
        return find(attends(userId));
    }

    /** Busca por nombre, apellidos o especialidad entre los doctores del paciente. */
    public List<DoctorResponse> searchByPatient(Long userId, String text) {
        if (text == null || text.isEmpty()) {
            return getByPatient(userId);
        }
        return find(attends(userId).and(nameContains(text).or(specialityContains(text))));
    }

    public DoctorResponse getById(Long id) {
        return doctorMapper.toResponse(findEntity(id));
    }

    public DoctorResponse getByDni(String dni) {
        return doctorRepository.findByDniIgnoreCase(dni)
                .filter(Doctor::isApproved)
                .map(doctorMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("No existe ningún doctor con ese DNI"));
    }

    public long count() {
        return doctorRepository.count(isApproved());
    }

    @Transactional
    public void signUp(DoctorSignUpRequest request) {
        if (doctorRepository.existsByDniIgnoreCase(request.dni())) {
            throw new ConflictException("El DNI ya está registrado");
        }
        if (doctorRepository.existsByMedicalReg(request.medicalReg())) {
            throw new ConflictException("El número de colegiado ya está registrado");
        }

        Doctor doctor = doctorMapper.toEntity(request);
        doctor.setSpecialities(findSpecialities(request.specialities()));
        doctorRepository.save(doctor);

        DoctorAccess access = new DoctorAccess();
        access.setDoctor(doctor);
        access.setPassword(passwordEncoder.encode(request.password()));
        access.setRole(DOCTOR_ROLE);
        doctorAccessRepository.save(access);
    }

    @Transactional
    public DoctorResponse update(Long id, DoctorUpdateRequest request) {
        Doctor doctor = findEntity(id);
        doctorMapper.updateEntity(request, doctor);
        if (request.specialities() != null) {
            doctor.setSpecialities(findSpecialities(request.specialities()));
        }
        return doctorMapper.toResponse(doctor);
    }

    @Transactional
    public DoctorResponse setActive(Long id, boolean active) {
        Doctor doctor = findEntity(id);
        doctor.setActive(active);
        return doctorMapper.toResponse(doctor);
    }

    private Doctor findEntity(Long id) {
        return doctorRepository.findById(id)
                .filter(Doctor::isApproved)
                .orElseThrow(() -> new ResourceNotFoundException("No existe el doctor con ID " + id));
    }

    private Set<Speciality> findSpecialities(List<SpecialityRequest> requests) {
        Set<Long> ids = requests.stream().map(SpecialityRequest::id).collect(Collectors.toSet());
        List<Speciality> specialities = specialityRepository.findAllById(ids);
        if (specialities.size() != ids.size()) {
            throw new ResourceNotFoundException("Alguna de las especialidades indicadas no existe");
        }
        return new LinkedHashSet<>(specialities);
    }

    private List<DoctorResponse> find(Specification<Doctor> specification) {
        return doctorMapper.toResponseList(doctorRepository.findAll(isApproved().and(specification)));
    }
}
