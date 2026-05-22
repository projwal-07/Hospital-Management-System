package test;

import model.Appointment;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import service.AppointmentService;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AppointmentServiceTest {
    @TempDir
    Path tempDir;

    @Test
    void addAppointmentStoresRecord() {
        AppointmentService service = new AppointmentService(tempDir.resolve("appointments.csv"));
        int before = service.getAllAppointments().size();

        service.addAppointment(new Appointment("APT999", "Test Patient", "Dr. Test", LocalDate.now(), LocalTime.of(9, 15), "General", "Scheduled"));

        assertEquals(before + 1, service.getAllAppointments().size(), "Expected appointment count to increase by one.");
        assertTrue(service.searchText("APT999").stream().anyMatch(a -> a.getId().equals("APT999")), "Expected added appointment to be searchable.");
    }

    @Test
    void insertionSortAppointmentsByDate() {
        AppointmentService service = new AppointmentService(tempDir.resolve("appointments.csv"));
        service.addAppointment(new Appointment("APT000", "Early Patient", "Dr. Early", LocalDate.of(2020, 1, 1), LocalTime.NOON, "General", "Completed"));

        assertEquals("APT000", service.sortByDate().get(0).getId(), "Expected earliest appointment date to sort first.");
    }
}
