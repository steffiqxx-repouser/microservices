package com.example.appointment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.example.appointment.domain.Appointment;
import com.example.appointment.domain.CreateAppointmentRequest;
import com.example.appointment.service.AppointmentService;

class AppointmentServiceApplicationTests {

    private AppointmentService service;

    @BeforeEach
    void setUp() {
        service = new AppointmentService();
    }

    @Test
    void createAssignsBookingDetailsAndStoresAppointment() {
        LocalDateTime scheduledAt = LocalDateTime.of(2026, 12, 8, 10, 30);
        CreateAppointmentRequest request = new CreateAppointmentRequest();
        request.setPatientId(15L);
        request.setDoctorId(23L);
        request.setScheduledAt(scheduledAt);

        Appointment appointment = service.create(request);

        assertEquals(100L, appointment.getId());
        assertEquals(15L, appointment.getPatientid());
        assertEquals(23L, appointment.getDoctorId());
        assertEquals(scheduledAt, appointment.getScheduledAt());
        assertEquals("BOOKED", appointment.getStatus());
        assertEquals(appointment, service.findById(100L));
    }

    @Test
    void createAssignsDistinctIncreasingIds() {
        CreateAppointmentRequest request = new CreateAppointmentRequest();

        Appointment first = service.create(request);
        Appointment second = service.create(request);

        assertEquals(100L, first.getId());
        assertEquals(101L, second.getId());
    }

    @Test
    void findByIdReturnsNullWhenAppointmentIsUnknown() {
        assertNull(service.findById(999L));
    }
}
