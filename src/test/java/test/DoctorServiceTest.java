package test;

import model.Doctor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import service.DoctorService;

import java.nio.file.Path;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DoctorServiceTest {
    @TempDir
    Path tempDir;

    @Test
    void addAndBinarySearchDoctorById() {
        DoctorService service = new DoctorService(tempDir.resolve("doctors.csv"));
        service.addDoctor(new Doctor("D999", "Dr. Test", "Radiology", 5, "444", "test@hms.com", "Yes"));

        assertTrue(service.searchById("D999").isPresent(), "Expected binary search to find doctor after ID sort.");
    }

    @Test
    void selectionSortDoctorsBySpecialization() {
        DoctorService service = new DoctorService(tempDir.resolve("doctors.csv"));

        assertEquals("Cardiology", service.sortBySpecialization().get(0).getSpecialization(), "Expected Cardiology to sort first alphabetically.");
    }

    @Test
    void generateNextDoctorIdUsesHighestExistingId() {
        DoctorService service = new DoctorService(tempDir.resolve("doctors.csv"));

        assertEquals("D006", service.generateNextDoctorId(), "Expected next ID after seeded D005.");
    }

    @Test
    void doctorIdLicenseAndRegistrationExistChecksWork() {
        DoctorService service = new DoctorService(tempDir.resolve("doctors.csv"));
        Doctor doctor = richDoctor("D050", "LIC050", "REG050");

        assertTrue(service.addDoctor(doctor), "Expected new doctor to be saved.");
        assertTrue(service.doctorIdExists("D050"), "Expected doctor ID lookup to find saved doctor.");
        assertTrue(service.licenseNumberExists("LIC050"), "Expected license lookup to find saved license.");
        assertTrue(service.registrationNumberExists("REG050"), "Expected registration lookup to find saved registration.");
    }

    @Test
    void updateDoctorReplacesExistingRecord() {
        DoctorService service = new DoctorService(tempDir.resolve("doctors.csv"));
        Doctor doctor = richDoctor("D060", "LIC060", "REG060");
        service.addDoctor(doctor);
        doctor.setName("Dr. Updated");

        assertTrue(service.updateDoctor(doctor), "Expected existing doctor to update.");
        assertEquals("Dr. Updated", service.getDoctorById("D060").getName(), "Expected updated name to persist.");
    }

    @Test
    void searchDoctorsFindsByNameAndSpecialization() {
        DoctorService service = new DoctorService(tempDir.resolve("doctors.csv"));

        assertFalse(service.searchDoctors("Brown").isEmpty(), "Expected search to find Dr. Brown.");
        assertFalse(service.searchDoctors("Cardiology").isEmpty(), "Expected search to find Cardiology doctors.");
    }

    @Test
    void preventDuplicateLicenseNumber() {
        DoctorService service = new DoctorService(tempDir.resolve("doctors.csv"));

        assertTrue(service.addDoctor(richDoctor("D070", "LIC070", "REG070")), "Expected first doctor to save.");
        assertFalse(service.addDoctor(richDoctor("D071", "LIC070", "REG071")), "Expected duplicate license to be rejected.");
    }

    @Test
    void invalidWorkingTimeCanBeDetectedBeforeSave() {
        Doctor doctor = richDoctor("D080", "LIC080", "REG080");
        doctor.setStartTime(LocalTime.of(17, 0));
        doctor.setEndTime(LocalTime.of(9, 0));

        assertFalse(doctor.getStartTime().isBefore(doctor.getEndTime()), "Expected invalid working time to fail validation.");
    }

    private Doctor richDoctor(String id, String license, String registration) {
        return new Doctor(id, "Dr. Example", "Male", "1980-01-01", "9876543210", "example@hms.com",
                10, "Cardiology", "Cardiology", "MBBS, MD Cardiology", license, registration,
                150.0, "2020-01-01", "Active", "MONDAY;TUESDAY;WEDNESDAY;THURSDAY;FRIDAY",
                LocalTime.of(9, 0), LocalTime.of(17, 0), LocalTime.of(12, 0), LocalTime.of(13, 0),
                30, "12", "Level 2", "Health Street", "Sydney", "NSW", "2000", "Australia");
    }
}
