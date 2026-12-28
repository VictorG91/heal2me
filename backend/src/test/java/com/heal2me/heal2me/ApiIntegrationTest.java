package com.heal2me.heal2me;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import com.jayway.jsonpath.JsonPath;

import com.heal2me.heal2me.entities.Appointment;
import com.heal2me.heal2me.entities.Doctor;
import com.heal2me.heal2me.entities.Speciality;
import com.heal2me.heal2me.repositories.AppointmentRepository;
import com.heal2me.heal2me.repositories.DoctorRepository;
import com.heal2me.heal2me.repositories.SpecialityRepository;
import com.heal2me.heal2me.repositories.UserRepository;

/** Recorre la API con el mismo JSON que envía el frontend. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ApiIntegrationTest {

    private static final String USER_DNI = "11111111H";
    private static final String DOCTOR_DNI = "22222222J";
    private static final String ADMIN_DNI = "00000000T";
    private static final String PASSWORD = "test-password"; // la misma que en application.properties

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SpecialityRepository specialityRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    private Long specialityId;
    private String token;
    private String doctorToken;
    private String adminToken;

    @BeforeEach
    void setUp() throws Exception {
        Speciality speciality = new Speciality();
        speciality.setName("Cardiología");
        specialityId = specialityRepository.save(speciality).getId();

        signUpUser(USER_DNI).andExpect(status().isCreated());
        signUpDoctor(DOCTOR_DNI, 4242).andExpect(status().isCreated());
        adminToken = tokenFor(ADMIN_DNI, "admin");
        as(adminToken, put("/api/admin/doctors/" + doctorId(DOCTOR_DNI) + "/approve")).andExpect(status().isOk());

        token = tokenFor(USER_DNI, "user");
        doctorToken = tokenFor(DOCTOR_DNI, "doctor");
    }

    @Test
    void rejectsWrongPasswordAndRequestsWithoutToken() throws Exception {
        login(USER_DNI, "mala", "user").andExpect(status().isForbidden());
        mockMvc.perform(get("/api/users/all")).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/users/all").header("Authorization", "Bearer no-es-un-token"))
                .andExpect(status().isForbidden());
    }

    @Test
    void signUpRejectsDuplicatedAndInvalidDni() throws Exception {
        signUpUser(USER_DNI).andExpect(status().isConflict());
        signUpUser("mal").andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.dni").exists());
    }

    @Test
    void returnsTheFieldNamesTheFrontendExpects() throws Exception {
        authorized(get("/api/doctors/dni/" + DOCTOR_DNI))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.last_name").value("Pérez"))
                .andExpect(jsonPath("$.medical_reg").value(4242))
                .andExpect(jsonPath("$.discharge_date").exists())
                .andExpect(jsonPath("$.specialities[0].name").value("Cardiología"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void missingResourcesReturn404AndEmptyListsReturn200() throws Exception {
        authorized(get("/api/doctors/id/999999")).andExpect(status().isNotFound());
        authorized(get("/api/appointments/by-user/" + USER_DNI))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void appointmentLifecycle() throws Exception {
        LocalDate today = LocalDate.now();
        saveAppointment(today.atStartOfDay()); // por la API no se puede: ya ha pasado
        String created = createAppointment(today.plusDays(1) + "T00:00:00.000Z").andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("pending"))
                .andReturn().getResponse().getContentAsString();

        // Los dos extremos del día: las 00:00 de hoy son "hoy" y las 00:00 de mañana son "futuras"
        asDoctor(get("/api/appointments/today/" + DOCTOR_DNI)).andExpect(jsonPath("$", hasSize(1)));
        asDoctor(get("/api/appointments/future/" + DOCTOR_DNI)).andExpect(jsonPath("$", hasSize(1)));

        Integer id = JsonPath.read(created, "$.id");
        String url = "/api/appointments/profile/updateAppointment/" + id;
        asDoctor(put(url).contentType(MediaType.APPLICATION_JSON)
                .content(created.replace("\"report\":null", "\"report\":\"Todo bien\"")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.report").value("Todo bien"))
                .andExpect(jsonPath("$.status").value("pending"));

        // El paciente puede cambiar sus notas, pero no el informe, ni modificándolo ni borrándolo
        for (String report : List.of("\"Falso\"", "null")) {
            authorized(put(url).contentType(MediaType.APPLICATION_JSON)
                    .content(created.replace("\"report\":null", "\"report\":" + report)
                            .replace("Revisión", "Notas nuevas")))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.notes").value("Notas nuevas"))
                    .andExpect(jsonPath("$.report").value("Todo bien"));
        }

    }

    @Test
    void publicRatingsDoNotExposePersonalData() throws Exception {
        authorized(post("/api/ratings/addRating").param("dniUser", USER_DNI).param("dniDoctor", DOCTOR_DNI)
                .contentType(MediaType.APPLICATION_JSON).content("{\"rating\":5,\"feedback\":\"Genial\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/ratings/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].user.name").value("Ana"))
                .andExpect(jsonPath("$[0].user.dni").doesNotExist())
                .andExpect(jsonPath("$[0].user.phone").doesNotExist())
                .andExpect(jsonPath("$[0].user.email").doesNotExist());
    }

    @Test
    void nobodyReachesOtherPeoplesData() throws Exception {
        String created = createAppointment(LocalDate.now().plusDays(1) + "T10:00:00.000Z")
                .andReturn().getResponse().getContentAsString();
        Integer appointmentId = JsonPath.read(created, "$.id");
        Integer patientId = JsonPath.read(created, "$.user.id");
        Integer doctorId = JsonPath.read(created, "$.doctor.id");

        String otherDni = "33333333P";
        signUpUser(otherDni).andExpect(status().isCreated());
        String other = tokenFor(otherDni, "user");
        String appointmentUrl = "/api/appointments/profile/updateAppointment/" + appointmentId;

        for (String url : List.of(
                "/api/users/all", "/api/users/allActive", "/api/users/search?data=a",
                "/api/users/dni/" + USER_DNI, "/api/users/id/" + patientId, "/api/users/doctorsList/" + patientId,
                "/api/doctors/patientsList/" + doctorId, "/api/doctors/patientsSearch/" + doctorId,
                "/api/appointments/by-status/pending", "/api/appointments/by-user/" + USER_DNI,
                "/api/appointments/by-doctor/" + DOCTOR_DNI, "/api/appointments/today/" + DOCTOR_DNI,
                "/api/appointments/by-doctor-user/future-date/" + DOCTOR_DNI + "/" + USER_DNI,
                "/api/ratings/by-user/" + USER_DNI)) {
            as(other, get(url)).andExpect(status().isForbidden());
        }
        as(other, put(appointmentUrl).contentType(MediaType.APPLICATION_JSON).content(created))
                .andExpect(status().isForbidden());
        as(other, put("/api/appointments/profile/cancelAppointment/" + appointmentId))
                .andExpect(status().isForbidden());
        as(other, put("/api/users/disabled/" + patientId)).andExpect(status().isForbidden());
        as(other, put("/api/doctors/disabled/" + doctorId)).andExpect(status().isForbidden());

        // El doctor sí gestiona la cita y ve a su paciente, pero no puede citar a quien no lo es
        asDoctor(put(appointmentUrl).contentType(MediaType.APPLICATION_JSON).content(created))
                .andExpect(status().isOk());
        asDoctor(get("/api/doctors/patientsList/" + doctorId)).andExpect(jsonPath("$", hasSize(1)));
        as(doctorToken, newAppointment(USER_DNI, LocalDate.now().plusDays(2) + "T10:00:00"))
                .andExpect(status().isCreated());
        as(doctorToken, newAppointment(otherDni, LocalDate.now().plusDays(2) + "T10:00:00"))
                .andExpect(status().isForbidden());
    }

    @Test
    void sameDniWithTheOtherRoleIsNotEnough() throws Exception {
        signUpUser(DOCTOR_DNI).andExpect(status().isCreated());
        String patientToken = tokenFor(DOCTOR_DNI, "user");
        as(patientToken, get("/api/users/dni/" + DOCTOR_DNI)).andExpect(status().isOk());
        as(patientToken, get("/api/appointments/by-doctor/" + DOCTOR_DNI)).andExpect(status().isForbidden());
    }

    @Test
    void slotIsTakenUntilTheAppointmentIsCanceled() throws Exception {
        String slot = LocalDate.now().plusDays(3) + "T10:00:00";
        String otherSlot = LocalDate.now().plusDays(3) + "T11:00:00";
        signUpUser("33333333P");
        String other = tokenFor("33333333P", "user");

        String created = createAppointment(slot).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        as(other, newAppointment("33333333P", slot)).andExpect(status().isConflict());

        // Tampoco vale pedir otra hora y moverla después a la ocupada
        String second = as(other, newAppointment("33333333P", otherSlot)).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        as(other, updateAppointment(second, second.replace(otherSlot, slot))).andExpect(status().isConflict());

        authorized(updateAppointment(created, created.replace("pending", "canceled")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("canceled"));
        as(other, updateAppointment(second, second.replace(otherSlot, slot))).andExpect(status().isOk());

        // El hueco ya es de otro paciente: ni el doctor puede reactivar la cita cancelada
        asDoctor(updateAppointment(created, created)).andExpect(status().isConflict());
    }

    @Test
    void patientCanOnlyCancel() throws Exception {
        String created = createAppointment(LocalDate.now().plusDays(3) + "T10:00:00")
                .andReturn().getResponse().getContentAsString();
        authorized(updateAppointment(created, created.replace("pending", "completed")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("pending"));
        asDoctor(updateAppointment(created, created.replace("pending", "completed")))
                .andExpect(jsonPath("$.status").value("completed"));
        authorized(updateAppointment(created, created.replace("pending", "canceled"))).andExpect(status().isConflict());
    }

    @Test
    void rejectsPastDatesAndInactiveDoctors() throws Exception {
        createAppointment(LocalDate.now().minusDays(1) + "T10:00:00").andExpect(status().isConflict());

        Doctor doctor = doctorRepository.findByDniIgnoreCase(DOCTOR_DNI).orElseThrow();
        doctor.setActive(false);
        createAppointment(LocalDate.now().plusDays(3) + "T10:00:00").andExpect(status().isConflict());
    }

    @Test
    void doctorCanWriteTheReportOfAPastAppointment() throws Exception {
        Long id = saveAppointment(LocalDateTime.of(2025, 1, 10, 9, 0));
        asDoctor(put("/api/appointments/profile/updateAppointment/" + id).contentType(MediaType.APPLICATION_JSON)
                .content("{\"appointments_date\":\"2025-01-10T09:00:00\",\"status\":\"completed\",\"report\":\"Bien\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.report").value("Bien"));
    }

    @Test
    void newDoctorsWaitForApproval() throws Exception {
        String dni = "44444444A";
        signUpDoctor(dni, 5555).andExpect(status().isCreated());
        Long id = doctorId(dni);

        // Mientras está pendiente no puede entrar, ni aparece, ni se le puede pedir cita o valorar
        login(dni, PASSWORD, "doctor").andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("Tu alta está pendiente de que la apruebe un administrador"));
        login(dni, "mala", "doctor").andExpect(jsonPath("$.detail").value("Credenciales inválidas"));
        for (String url : List.of("/all", "/allEnable", "/region?region=Madrid", "/province?province=Madrid",
                "/search?data=Luis", "/searchByLocation?data=Madrid", "/search-speciality?speciality=Cardiología",
                "/search-spec-reg?speciality=Cardiología&region=Madrid")) {
            authorized(get("/api/doctors" + url)).andExpect(jsonPath("$", hasSize(1)))
                    .andExpect(jsonPath("$[0].dni").value(DOCTOR_DNI));
        }
        mockMvc.perform(get("/api/doctors/count")).andExpect(jsonPath("$").value(1));
        authorized(get("/api/doctors/id/" + id)).andExpect(status().isNotFound());
        authorized(get("/api/doctors/dni/" + dni)).andExpect(status().isNotFound());
        authorized(post("/api/appointments/profile/addAppointment").param("userDni", USER_DNI)
                .param("doctorDni", dni).param("specialityId", specialityId.toString())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"appointments_date\":\"%sT10:00:00\"}".formatted(LocalDate.now().plusDays(3))))
                .andExpect(status().isNotFound());
        authorized(post("/api/ratings/addRating").param("dniUser", USER_DNI).param("dniDoctor", dni)
                .contentType(MediaType.APPLICATION_JSON).content("{\"rating\":5,\"feedback\":\"Genial\"}"))
                .andExpect(status().isNotFound());

        as(adminToken, get("/api/admin/doctors/pending")).andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].dni").value(dni));
        as(adminToken, put("/api/admin/doctors/" + id + "/approve")).andExpect(status().isOk());

        as(adminToken, get("/api/admin/doctors/pending")).andExpect(jsonPath("$", hasSize(0)));
        login(dni, PASSWORD, "doctor").andExpect(status().isOk());
        authorized(get("/api/doctors/all")).andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void rejectedDoctorsCanSignUpAgainButApprovedOnesCannotBeRejected() throws Exception {
        signUpDoctor("44444444A", 5555);
        as(adminToken, delete("/api/admin/doctors/" + doctorId("44444444A"))).andExpect(status().isNoContent());
        login("44444444A", PASSWORD, "doctor").andExpect(status().isForbidden());
        signUpDoctor("44444444A", 5555).andExpect(status().isCreated());

        as(adminToken, delete("/api/admin/doctors/" + doctorId(DOCTOR_DNI))).andExpect(status().isConflict());
    }

    @Test
    void onlyAdminsManageSignUpsAndTheyDoNotSeeMedicalData() throws Exception {
        signUpDoctor("44444444A", 5555);
        String url = "/api/admin/doctors/" + doctorId("44444444A");
        mockMvc.perform(get("/api/admin/doctors/pending")).andExpect(status().isForbidden());
        for (String bearer : List.of(token, doctorToken)) {
            as(bearer, get("/api/admin/doctors/pending")).andExpect(status().isForbidden());
            as(bearer, put(url + "/approve")).andExpect(status().isForbidden());
            as(bearer, delete(url)).andExpect(status().isForbidden());
        }
        login(USER_DNI, PASSWORD, "admin").andExpect(status().isForbidden());

        as(adminToken, get("/api/appointments/by-status/pending")).andExpect(status().isForbidden());
        as(adminToken, get("/api/appointments/by-user/" + USER_DNI)).andExpect(status().isForbidden());
    }

    @Test
    void loginIsBlockedAfterFiveFailures() throws Exception {
        String dni = "77777777B"; // el contador dura más que el test, así que no se comparte con los demás
        signUpUser(dni).andExpect(status().isCreated());
        for (int i = 0; i < 5; i++) {
            login(dni, "mala", "user").andExpect(status().isForbidden());
        }
        login(dni, PASSWORD, "user").andExpect(status().isTooManyRequests());
        login(dni.toLowerCase(), PASSWORD, "user").andExpect(status().isTooManyRequests());
        login(USER_DNI, PASSWORD, "user").andExpect(status().isOk());
    }

    @Test
    void disabledAccountsLoseAccessAtOnceAndOnlyAdminsRestoreThem() throws Exception {
        Long doctorId = doctorId(DOCTOR_DNI);
        as(adminToken, put("/api/doctors/disabled/" + doctorId)).andExpect(status().isOk());

        // Pierde la sesión que ya tenía abierta, no puede volver a entrar y deja de salir en las búsquedas
        asDoctor(get("/api/appointments/by-doctor/" + DOCTOR_DNI)).andExpect(status().isUnauthorized());
        asDoctor(put("/api/doctors/enabled/" + doctorId)).andExpect(status().isUnauthorized());
        login(DOCTOR_DNI, PASSWORD, "doctor").andExpect(status().isForbidden()).andExpect(
                jsonPath("$.detail").value("Tu cuenta está desactivada. Contacta con nosotros para recuperarla"));
        authorized(get("/api/doctors/search?data=Luis")).andExpect(jsonPath("$", hasSize(0)));

        authorized(put("/api/doctors/enabled/" + doctorId)).andExpect(status().isForbidden());
        as(adminToken, put("/api/doctors/enabled/" + doctorId)).andExpect(status().isOk());
        asDoctor(get("/api/appointments/by-doctor/" + DOCTOR_DNI)).andExpect(status().isOk());

        // Un paciente también puede desactivar su propia cuenta
        Long userId = userRepository.findByDniIgnoreCase(USER_DNI).orElseThrow().getId();
        authorized(put("/api/users/disabled/" + userId)).andExpect(status().isOk());
        authorized(get("/api/users/dni/" + USER_DNI)).andExpect(status().isUnauthorized());
        login(USER_DNI, PASSWORD, "user").andExpect(status().isForbidden());
    }

    @Test
    void signUpRejectsShortPasswords() throws Exception {
        send(post("/api/users/profile/addUser"), """
                {"name":"Ana","last_name":"Prueba","dni":"88888888Y","birthday":"1990-05-15","phone":"600111222",
                 "email":"ana@example.com","password":"1234567"}
                """).andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.password").exists());
    }

    @Test
    void cancelingKeepsTheAppointmentAndFreesItsHour() throws Exception {
        LocalDate day = LocalDate.now().plusDays(3);
        String busyHours = "/api/appointments/busy-hours/" + doctorId(DOCTOR_DNI) + "?date=" + day;
        String created = createAppointment(day + "T10:00:00").andReturn().getResponse().getContentAsString();
        String cancelUrl = "/api/appointments/profile/cancelAppointment/" + JsonPath.<Integer>read(created, "$.id");
        createAppointment(day.plusDays(1) + "T12:00:00");
        authorized(get(busyHours)).andExpect(jsonPath("$", hasSize(1))).andExpect(jsonPath("$[0]").value("10:00:00"));

        authorized(put(cancelUrl)).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("canceled"));

        authorized(get(busyHours)).andExpect(jsonPath("$", hasSize(0)));
        // El paciente la sigue viendo, marcada como cancelada; en la agenda del doctor ya no está
        authorized(get("/api/appointments/by-user/future-date/" + USER_DNI)).andExpect(jsonPath("$", hasSize(2)));
        asDoctor(get("/api/appointments/future/" + DOCTOR_DNI)).andExpect(jsonPath("$", hasSize(1)));
        asDoctor(get("/api/appointments/by-doctor/" + DOCTOR_DNI)).andExpect(jsonPath("$", hasSize(2)));
        // Y el paciente no puede cambiarle la fecha
        authorized(updateAppointment(created, created)).andExpect(status().isConflict());
    }

    @Test
    void patientsCannotCancelPastAppointments() throws Exception {
        Long past = saveAppointment(LocalDateTime.of(2025, 1, 10, 9, 0));
        String cancelUrl = "/api/appointments/profile/cancelAppointment/" + past;
        authorized(put(cancelUrl)).andExpect(status().isConflict());
        asDoctor(put(cancelUrl)).andExpect(status().isOk());
    }

    @Test
    void theSpecialityMustBeOneOfTheDoctors() throws Exception {
        Speciality other = new Speciality();
        other.setName("Dermatología");
        other = specialityRepository.save(other);
        authorized(post("/api/appointments/profile/addAppointment").param("userDni", USER_DNI)
                .param("doctorDni", DOCTOR_DNI).param("specialityId", other.getId().toString())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"appointments_date\":\"%sT10:00:00\"}".formatted(LocalDate.now().plusDays(3))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("El doctor no atiende esa especialidad"));
    }

    private Long doctorId(String dni) {
        return doctorRepository.findByDniIgnoreCase(dni).orElseThrow().getId();
    }

    private ResultActions signUpDoctor(String dni, int medicalReg) throws Exception {
        return send(post("/api/doctors/profile/addDoctor"), """
                {"name":"Luis","last_name":"Pérez","dni":"%s","birthday":"1980-01-01","phone":"600111222",
                 "email":"luis@example.com","biography":"Bio","medical_reg":"%d","photo":"https://example.com/a.jpg",
                 "province":"Madrid","region":"Madrid","specialities":[{"id":%d,"name":"Cardiología"}],"password":"%s"}
                """.formatted(dni, medicalReg, specialityId, PASSWORD));
    }

    private Long saveAppointment(LocalDateTime date) {
        Appointment appointment = new Appointment();
        appointment.setUser(userRepository.findByDniIgnoreCase(USER_DNI).orElseThrow());
        appointment.setDoctor(doctorRepository.findByDniIgnoreCase(DOCTOR_DNI).orElseThrow());
        appointment.setSpeciality(specialityRepository.findById(specialityId).orElseThrow());
        appointment.setAppointmentsDate(date);
        return appointmentRepository.save(appointment).getId();
    }

    private MockHttpServletRequestBuilder updateAppointment(String original, String json) {
        Integer id = JsonPath.read(original, "$.id");
        return put("/api/appointments/profile/updateAppointment/" + id)
                .contentType(MediaType.APPLICATION_JSON).content(json);
    }

    // El formulario envía también los campos de doctor vacíos y deben ignorarse
    private ResultActions signUpUser(String dni) throws Exception {
        return send(post("/api/users/profile/addUser"), """
                {"name":"Ana","last_name":"Prueba","dni":"%s","birthday":"1990-05-15","phone":"600111222",
                 "email":"ana@example.com","biography":null,"medical_reg":null,"photo":null,
                 "province":[""],"region":[""],"specialities":[],"password":"%s"}
                """.formatted(dni, PASSWORD));
    }

    private ResultActions login(String dni, String password, String role) throws Exception {
        return send(post("/api/auth/login"), """
                {"dni":"%s","password":"%s","role":"%s"}
                """.formatted(dni, password, role));
    }

    private String tokenFor(String dni, String role) throws Exception {
        return JsonPath.read(login(dni, PASSWORD, role).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(), "$.token");
    }

    private ResultActions createAppointment(String date) throws Exception {
        return authorized(newAppointment(USER_DNI, date));
    }

    private MockHttpServletRequestBuilder newAppointment(String userDni, String date) {
        return post("/api/appointments/profile/addAppointment")
                .param("userDni", userDni).param("doctorDni", DOCTOR_DNI)
                .param("specialityId", specialityId.toString())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"appointments_date\":\"%s\",\"notes\":\"Revisión\"}".formatted(date));
    }

    private ResultActions send(MockHttpServletRequestBuilder request, String json) throws Exception {
        return mockMvc.perform(request.contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private ResultActions authorized(MockHttpServletRequestBuilder request) throws Exception {
        return as(token, request);
    }

    private ResultActions asDoctor(MockHttpServletRequestBuilder request) throws Exception {
        return as(doctorToken, request);
    }

    private ResultActions as(String bearer, MockHttpServletRequestBuilder request) throws Exception {
        return mockMvc.perform(request.header("Authorization", "Bearer " + bearer));
    }
}
