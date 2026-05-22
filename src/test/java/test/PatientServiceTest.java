package test;

import model.Patient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import service.PatientService;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatientServiceTest {
    @TempDir
    Path tempDir;

    @Test
    void addPatientStoresRecord() {
        PatientService service = new PatientService(tempDir.resolve("patients.csv"));
        int before = service.getAllPatients().size();

        service.addPatient(new Patient("PX01", "Alice Green", "Female", 29, "111", "alice@demo.com", "A+", "Demo Street"));

        assertEquals(before + 1, service.getAllPatients().size(), "Expected patient count to increase by one.");
        assertTrue(service.searchById("PX01").isPresent(), "Expected newly added patient to be searchable by ID.");
    }

    @Test
    void searchPatientByIdReturnsExpectedRecord() {
        PatientService service = new PatientService(tempDir.resolve("patients.csv"));

        Patient actual = service.searchById("P001").orElseThrow();

        assertEquals("John Doe", actual.getName(), "Expected P001 to match seeded John Doe record.");
    }

    @Test
    void sortPatientsByNameUsesBubbleSortOrder() {
        PatientService service = new PatientService(tempDir.resolve("patients.csv"));
        service.addPatient(new Patient("PX02", "Aaron Blue", "Male", 22, "222", "aaron@demo.com", "B+", "Alpha Road"));

        List<Patient> sorted = service.sortByName();

        assertEquals("Aaron Blue", sorted.get(0).getName(), "Expected alphabetically first patient after sorting.");
    }

    @Test
    void deletePatientRemovesRecord() {
        PatientService service = new PatientService(tempDir.resolve("patients.csv"));

        assertTrue(service.deletePatient("P001"), "Expected delete to return true for existing patient.");
        assertFalse(service.searchById("P001").isPresent(), "Expected deleted patient to no longer be found.");
    }

    @Test
    void saveAndLoadCsvPreservesData() {
        Path file = tempDir.resolve("patients.csv");
        PatientService service = new PatientService(file);
        service.addPatient(new Patient("PX03", "CSV Person", "Other", 40, "333", "csv@demo.com", "AB-", "CSV Lane"));

        PatientService reloaded = new PatientService(file);

        assertTrue(reloaded.searchById("PX03").isPresent(), "Expected saved patient to load from CSV.");
    }
}
