package com.heal2me.heal2me.services;

import static com.heal2me.heal2me.specifications.AppointmentSpecifications.hasDoctor;
import static com.heal2me.heal2me.specifications.AppointmentSpecifications.hasDoctorId;
import static com.heal2me.heal2me.specifications.AppointmentSpecifications.hasStatus;
import static com.heal2me.heal2me.specifications.AppointmentSpecifications.hasUser;
import static com.heal2me.heal2me.specifications.AppointmentSpecifications.isAfter;
import static com.heal2me.heal2me.specifications.AppointmentSpecifications.isAt;
import static com.heal2me.heal2me.specifications.AppointmentSpecifications.isBefore;
import static com.heal2me.heal2me.specifications.AppointmentSpecifications.isFrom;
import static com.heal2me.heal2me.specifications.AppointmentSpecifications.isNotCanceled;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.heal2me.heal2me.dto.request.AppointmentCreateRequest;
import com.heal2me.heal2me.dto.request.AppointmentUpdateRequest;
import com.heal2me.heal2me.dto.response.AppointmentResponse;
import com.heal2me.heal2me.entities.Appointment;
import com.heal2me.heal2me.entities.AppointmentStatus;
import com.heal2me.heal2me.entities.Doctor;
import com.heal2me.heal2me.entities.Speciality;
import com.heal2me.heal2me.entities.User;
import com.heal2me.heal2me.exceptions.ConflictException;
import com.heal2me.heal2me.exceptions.ResourceNotFoundException;
import com.heal2me.heal2me.mappers.AppointmentMapper;
import com.heal2me.heal2me.repositories.AppointmentRepository;
import com.heal2me.heal2me.repositories.DoctorRepository;
import com.heal2me.heal2me.repositories.SpecialityRepository;
import com.heal2me.heal2me.repositories.UserRepository;
import com.heal2me.heal2me.security.AccessPolicy;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;
    private final DoctorRepository doctorRepository;
    private final SpecialityRepository specialityRepository;
    private final AppointmentMapper appointmentMapper;
    private final AccessPolicy accessPolicy;

    public List<AppointmentResponse> getAllByDoctor(String doctorDni) {
        return find(hasDoctor(doctorDni));
    }

    public List<AppointmentResponse> getAllByUser(String userDni) {
        return find(hasUser(userDni));
    }

    public List<AppointmentResponse> getAllByStatus(String status) {
        return find(hasStatus(status));
    }

    public List<AppointmentResponse> getAllByStatusAndUser(String status, String userDni) {
        return find(hasStatus(status).and(hasUser(userDni)));
    }

    public List<AppointmentResponse> getFutureByDoctor(String doctorDni) {
        return find(hasDoctor(doctorDni).and(isAfter(LocalDateTime.now())).and(isNotCanceled()));
    }

    public List<AppointmentResponse> getPastByDoctor(String doctorDni) {
        return find(hasDoctor(doctorDni).and(isBefore(LocalDateTime.now())).and(isNotCanceled()));
    }

    /** Incluye las canceladas, para que el paciente se entere si la cancela el doctor. */
    public List<AppointmentResponse> getFutureByUser(String userDni) {
        return find(hasUser(userDni).and(isAfter(LocalDateTime.now())));
    }

    public List<AppointmentResponse> getPastByUser(String userDni) {
        return find(hasUser(userDni).and(isBefore(LocalDateTime.now())).and(isNotCanceled()));
    }

    public List<AppointmentResponse> getFutureByDoctorAndUser(String doctorDni, String userDni) {
        return find(hasDoctor(doctorDni).and(hasUser(userDni)).and(isAfter(LocalDateTime.now())));
    }

    public List<AppointmentResponse> getPastByDoctorAndUser(String doctorDni, String userDni) {
        return find(hasDoctor(doctorDni).and(hasUser(userDni)).and(isBefore(LocalDateTime.now())));
    }

    /** Todas las citas de hoy sin cancelar, también las que ya han pasado. */
    public List<AppointmentResponse> getTodayByDoctor(String doctorDni) {
        LocalDate today = LocalDate.now();
        return find(hasDoctor(doctorDni).and(isOn(today)).and(isNotCanceled()));
    }

    /** Citas sin cancelar a partir de mañana. */
    public List<AppointmentResponse> getAfterTodayByDoctor(String doctorDni) {
        return find(hasDoctor(doctorDni)
                .and(isFrom(LocalDate.now().plusDays(1).atStartOfDay()))
                .and(isNotCanceled()));
    }

    /** Horas a las que el doctor ya tiene una cita ese día. */
    public List<LocalTime> getBusyHours(Long doctorId, LocalDate date) {
        return appointmentRepository.findAll(hasDoctorId(doctorId).and(isOn(date)).and(isNotCanceled())).stream()
                .map(appointment -> appointment.getAppointmentsDate().toLocalTime())
                .distinct()
                .sorted()
                .toList();
    }

    public long count() {
        return appointmentRepository.count(isNotCanceled());
    }

    @Transactional
    public AppointmentResponse create(String userDni, String doctorDni, Long specialityId,
            AppointmentCreateRequest request) {
        User user = userRepository.findByDniIgnoreCase(userDni)
                .orElseThrow(() -> new ResourceNotFoundException("No existe ningún usuario con ese DNI"));
        Doctor doctor = lockDoctor(doctorDni);
        Speciality speciality = specialityRepository.findById(specialityId)
                .orElseThrow(() -> new ResourceNotFoundException("No existe la especialidad con ID " + specialityId));

        if (doctor.getSpecialities().stream().noneMatch(own -> own.getId().equals(specialityId))) {
            throw new ConflictException("El doctor no atiende esa especialidad");
        }
        requireFreeSlot(doctor, request.appointmentsDate());

        Appointment appointment = new Appointment();
        appointment.setUser(user);
        appointment.setDoctor(doctor);
        appointment.setSpeciality(speciality);
        appointment.setAppointmentsDate(request.appointmentsDate());
        appointment.setNotes(request.notes());
        appointment.setStatus(AppointmentStatus.PENDING);

        return appointmentMapper.toResponse(appointmentRepository.save(appointment));
    }

    @Transactional
    public AppointmentResponse update(Long id, AppointmentUpdateRequest request) {
        Appointment appointment = findEntity(id);
        boolean isDoctor = accessPolicy.isDoctor(appointment.getDoctor().getDni());
        if (!isDoctor && AppointmentStatus.CANCELED.equals(appointment.getStatus())) {
            throw new ConflictException("La cita está cancelada");
        }
        String newStatus = resolveStatus(appointment, request.status(), isDoctor);

        // Solo se comprueba el hueco si se va a ocupar uno nuevo: así se puede editar el informe de una cita pasada
        boolean takesNewSlot = !appointment.getAppointmentsDate().equals(request.appointmentsDate())
                || AppointmentStatus.CANCELED.equals(appointment.getStatus());
        if (takesNewSlot && !AppointmentStatus.CANCELED.equals(newStatus)) {
            requireFreeSlot(lockDoctor(appointment.getDoctor().getDni()), request.appointmentsDate());
        }

        appointmentMapper.updateEntity(request, appointment);
        appointment.setStatus(newStatus);
        if (isDoctor) {
            appointment.setReport(request.report());
        }
        return appointmentMapper.toResponse(appointment);
    }

    @Transactional
    public AppointmentResponse cancel(Long id) {
        Appointment appointment = findEntity(id);
        requireCancelable(appointment, accessPolicy.isDoctor(appointment.getDoctor().getDni()));
        appointment.setStatus(AppointmentStatus.CANCELED);
        return appointmentMapper.toResponse(appointment);
    }

    /**
     * El doctor puede poner cualquier estado y el paciente solo cancelar. Cualquier otro estado que envíe el paciente
     * se ignora sin dar error, igual que el informe, porque reenvía la cita entera al cambiar la fecha.
     */
    private static String resolveStatus(Appointment appointment, String requested, boolean isDoctor) {
        String current = appointment.getStatus();
        if (requested == null) {
            return current;
        }
        if (isDoctor) {
            return requested;
        }
        if (!AppointmentStatus.CANCELED.equals(requested)) {
            return current;
        }
        requireCancelable(appointment, isDoctor);
        return requested;
    }

    /** El doctor sí puede cancelar una cita cuya hora ya ha pasado: por ejemplo, si el paciente no se presentó. */
    private static void requireCancelable(Appointment appointment, boolean isDoctor) {
        if (AppointmentStatus.COMPLETED.equals(appointment.getStatus())) {
            throw new ConflictException("No se puede cancelar una cita ya realizada");
        }
        if (!isDoctor && !appointment.getAppointmentsDate().isAfter(LocalDateTime.now())) {
            throw new ConflictException("No se puede cancelar una cita que ya ha pasado");
        }
    }

    private static Specification<Appointment> isOn(LocalDate date) {
        return isFrom(date.atStartOfDay()).and(isBefore(date.plusDays(1).atStartOfDay()));
    }

    /** El doctor debe estar bloqueado con {@link #lockDoctor} para que la comprobación sea fiable. */
    private void requireFreeSlot(Doctor doctor, LocalDateTime date) {
        if (!doctor.getActive()) {
            throw new ConflictException("El doctor no está disponible para nuevas citas");
        }
        if (!date.isAfter(LocalDateTime.now())) {
            throw new ConflictException("La fecha de la cita debe ser futura");
        }
        if (appointmentRepository.exists(hasDoctor(doctor.getDni()).and(isAt(date)).and(isNotCanceled()))) {
            throw new ConflictException("El doctor ya tiene una cita a esa hora");
        }
    }

    private Doctor lockDoctor(String dni) {
        return doctorRepository.findByDniForUpdate(dni)
                .filter(Doctor::isApproved)
                .orElseThrow(() -> new ResourceNotFoundException("No existe ningún doctor con ese DNI"));
    }

    private Appointment findEntity(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe la cita con ID " + id));
    }

    private List<AppointmentResponse> find(Specification<Appointment> specification) {
        return appointmentMapper.toResponseList(appointmentRepository.findAll(specification));
    }
}
