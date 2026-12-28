package com.heal2me.heal2me.services;

import static com.heal2me.heal2me.specifications.UserSpecifications.isActive;
import static com.heal2me.heal2me.specifications.UserSpecifications.isPatientOf;
import static com.heal2me.heal2me.specifications.UserSpecifications.nameContainsOrDniIs;

import java.util.List;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.heal2me.heal2me.dto.request.UserSignUpRequest;
import com.heal2me.heal2me.dto.request.UserUpdateRequest;
import com.heal2me.heal2me.dto.response.UserResponse;
import com.heal2me.heal2me.entities.User;
import com.heal2me.heal2me.entities.UserAccess;
import com.heal2me.heal2me.exceptions.ConflictException;
import com.heal2me.heal2me.exceptions.ResourceNotFoundException;
import com.heal2me.heal2me.mappers.UserMapper;
import com.heal2me.heal2me.repositories.UserAccessRepository;
import com.heal2me.heal2me.repositories.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private static final String USER_ROLE = "user";

    private final UserRepository userRepository;
    private final UserAccessRepository userAccessRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    public List<UserResponse> getAll() {
        return userMapper.toResponseList(userRepository.findAll());
    }

    public List<UserResponse> getAllActive() {
        return find(isActive());
    }

    public UserResponse getById(Long id) {
        return userMapper.toResponse(findEntity(id));
    }

    public UserResponse getByDni(String dni) {
        return userRepository.findByDniIgnoreCase(dni)
                .map(userMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("No existe ningún usuario con ese DNI"));
    }

    /** Busca por nombre, apellidos o DNI completo. */
    public List<UserResponse> search(String text) {
        return find(nameContainsOrDniIs(text));
    }

    public List<UserResponse> getPatientsByDoctor(Long doctorId) {
        return find(isPatientOf(doctorId));
    }

    /** Busca por nombre, apellidos o DNI completo entre los pacientes del doctor. */
    public List<UserResponse> searchPatientsByDoctor(Long doctorId, String text) {
        if (text == null || text.isEmpty()) {
            return getPatientsByDoctor(doctorId);
        }
        return find(isPatientOf(doctorId).and(nameContainsOrDniIs(text)));
    }

    public long count() {
        return userRepository.count();
    }

    @Transactional
    public void signUp(UserSignUpRequest request) {
        if (userRepository.existsByDniIgnoreCase(request.dni())) {
            throw new ConflictException("El DNI ya está registrado");
        }

        User user = userRepository.save(userMapper.toEntity(request));

        UserAccess access = new UserAccess();
        access.setUser(user);
        access.setPassword(passwordEncoder.encode(request.password()));
        access.setRole(USER_ROLE);
        userAccessRepository.save(access);
    }

    @Transactional
    public UserResponse update(Long id, UserUpdateRequest request) {
        User user = findEntity(id);
        userMapper.updateEntity(request, user);
        return userMapper.toResponse(user);
    }

    @Transactional
    public UserResponse setActive(Long id, boolean active) {
        User user = findEntity(id);
        user.setActive(active);
        return userMapper.toResponse(user);
    }

    private User findEntity(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe el usuario con ID " + id));
    }

    private List<UserResponse> find(Specification<User> specification) {
        return userMapper.toResponseList(userRepository.findAll(specification));
    }
}
