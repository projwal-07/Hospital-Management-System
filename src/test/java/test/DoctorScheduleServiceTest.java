package test;

import model.Appointment;
import model.TimeSlot;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import service.AppointmentService;
import service.DoctorScheduleService;
import service.DoctorService;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DoctorScheduleServiceTest {
    @TempDir
    Path tempDir;

    private DoctorScheduleService schedule(AppointmentService appointments) {
        DoctorService doctors = new DoctorService(tempDir.resolve("doctors.csv"));
        DoctorScheduleService schedule = new DoctorScheduleService(doctors, appointments);
        appointments.setScheduleService(schedule);
        return schedule;
    }

    @Test
    void generateSlotsForDoctorCreatesWorkingDaySlots() {
        AppointmentService appointments = new AppointmentService(tempDir.resolve("appointments.csv"));
        DoctorScheduleService schedule = schedule(appointments);

        List<TimeSlot> slots = schedule.generateSlotsForDoctor("D001", LocalDate.of(2024, 5, 23));

        assertTrue(slots.stream().anyMatch(slot -> slot.getStart().equals(LocalTime.of(9, 0))), "Expected 09:00 slot.");
        assertTrue(slots.stream().anyMatch(slot -> "Break".equals(slot.getStatus())), "Expected lunch break slot.");
    }

    @Test
    void isSlotBookedFindsExistingAppointment() {
        AppointmentService appointments = new AppointmentService(tempDir.resolve("appointments.csv"));
        DoctorScheduleService schedule = schedule(appointments);

        assertTrue(schedule.isSlotBooked("D001", LocalDate.of(2024, 5, 23), LocalTime.of(10, 30)), "Expected seeded D001 appointment to be booked.");
    }

    @Test
    void preventDoubleBooking() {
        AppointmentService appointments = new AppointmentService(tempDir.resolve("appointments.csv"));
        DoctorScheduleService schedule = schedule(appointments);

        Appointment duplicate = new Appointment("APT999", "P999", "Duplicate", "D001", "Dr. Smith",
                LocalDate.of(2024, 5, 23), LocalTime.of(10, 30), "Cardiology", "Scheduled", "000", "x@y.com");

        assertFalse(schedule.bookAppointment(duplicate), "Expected duplicate doctor/date/time booking to be rejected.");
    }

    @Test
    void getNextAvailableSlotReturnsSlot() {
        AppointmentService appointments = new AppointmentService(tempDir.resolve("appointments.csv"));
        DoctorScheduleService schedule = schedule(appointments);

        LocalDateTime next = schedule.getNextAvailableSlot("D001");

        assertNotNull(next, "Expected next available slot for seeded doctor.");
    }

    @Test
    void bookAppointmentSavesAvailableSlot() {
        AppointmentService appointments = new AppointmentService(tempDir.resolve("appointments.csv"));
        DoctorScheduleService schedule = schedule(appointments);
        Appointment appointment = new Appointment("APT998", "P008", "Barbara Clark", "D001", "Dr. Smith",
                LocalDate.of(2024, 5, 23), LocalTime.of(9, 0), "Cardiology", "Scheduled", "2109876543", "barbara@gmail.com");

        assertTrue(schedule.bookAppointment(appointment), "Expected available slot to book successfully.");
        assertTrue(schedule.isSlotBooked("D001", LocalDate.of(2024, 5, 23), LocalTime.of(9, 0)), "Expected booked appointment to update schedule data.");
    }
}
