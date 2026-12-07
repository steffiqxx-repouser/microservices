package com.example.monolith;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class HospitalMonolithApplicationTests {

    private PatientController controller;

    @BeforeEach
    void setUp() {
        controller = new PatientController();
    }

    @Test
    void getPatientsReturnsSeededPatients() {
        List<Patient> patients = controller.getPatients();

        assertEquals(10, patients.size());
        assertEquals("abc", patients.getFirst().getName());
    }

    @Test
    void getPatientByIdReturnsMatchingPatient() {
        Patient patient = controller.getPatientById(3L);

        assertEquals(3L, patient.getId());
        assertEquals("jkl", patient.getName());
    }

    @Test
    void getPatientByIdReturnsNotFoundForUnknownId() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> controller.getPatientById(999L));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Patient not found: 999", exception.getReason());
    }
}
