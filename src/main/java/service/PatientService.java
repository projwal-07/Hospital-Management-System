package service;

import algorithm.SearchAlgorithms;
import algorithm.SortAlgorithms;
import file.CSVHandler;
import model.Patient;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Manages patient records in memory and persists them to patients.csv.
 * Author: HMS Project Team
 * Date: 2026-05-22
 */
public class PatientService {
    private final CSVHandler<Patient> csvHandler;
    private final List<Patient> patients = new ArrayList<>();

    public PatientService() {
        this(Path.of("data", "patients.csv"));
    }

    public PatientService(Path path) {
        boolean firstRun = !Files.exists(path);
        csvHandler = new CSVHandler<>(path,
                new String[]{"ID", "Name", "Gender", "Age", "Phone", "Email", "Blood Group", "Address"},
                Patient::fromCsvRow);
        load();
        if (firstRun && patients.isEmpty()) {
            seed();
            save();
        }
    }

    public void addPatient(Patient patient) {
        patients.add(patient);
        save();
    }

    public boolean updatePatient(String id, Patient updated) {
        for (int i = 0; i < patients.size(); i++) {
            if (patients.get(i).getId().equalsIgnoreCase(id)) {
                patients.set(i, updated);
                save();
                return true;
            }
        }
        return false;
    }

    public boolean deletePatient(String id) {
        boolean removed = patients.removeIf(patient -> patient.getId().equalsIgnoreCase(id));
        if (removed) {
            save();
            System.out.println("[INFO] Patient " + id + " deleted successfully");
        }
        return removed;
    }

    public boolean deletePatientById(String id) {
        return deletePatient(id);
    }

    public Optional<Patient> searchById(String id) {
        return SearchAlgorithms.linearSearchPatientById(patients, id);
    }

    public List<Patient> searchByName(String name) {
        return SearchAlgorithms.linearSearchPatientsByName(patients, name);
    }

    public List<Patient> getAllPatients() {
        return new ArrayList<>(patients);
    }

    public List<Patient> sortByName() {
        List<Patient> copy = getAllPatients();
        SortAlgorithms.bubbleSortPatientsByName(copy);
        return copy;
    }

    public List<Patient> sortByNameThenId() {
        List<Patient> copy = getAllPatients();
        SortAlgorithms.bubbleSortPatientsByNameThenId(copy);
        return copy;
    }

    public void load() {
        patients.clear();
        patients.addAll(csvHandler.load());
    }

    public void save() {
        csvHandler.save(patients);
        System.out.println("[INFO] Data saved successfully: " + csvHandler.getFilePath());
        DataChangeNotifier.notifyDataChanged();
    }

    private void seed() {
        patients.add(new Patient("P001", "John Doe", "Male", 35, "9876543210", "johndoe@gmail.com", "O+", "123 Main Street, City"));
        patients.add(new Patient("P002", "Mary Jane", "Female", 28, "8765432109", "maryjane@gmail.com", "A+", "44 Lake Road, City"));
        patients.add(new Patient("P003", "Robert William", "Male", 42, "7654321098", "robertw@gmail.com", "B-", "78 Garden Avenue, City"));
        patients.add(new Patient("P004", "Patricia Davis", "Female", 31, "6543210987", "patricia@gmail.com", "AB+", "91 Central Street, City"));
        patients.add(new Patient("P005", "Michael Lee", "Male", 45, "5432109876", "michael@gmail.com", "O-", "22 River Drive, City"));
        patients.add(new Patient("P006", "Linda White", "Female", 29, "4321098765", "linda@gmail.com", "B+", "34 North Street, City"));
        patients.add(new Patient("P007", "David Martin", "Male", 38, "3210987654", "davidm@gmail.com", "A-", "56 South Road, City"));
        patients.add(new Patient("P008", "Barbara Clark", "Female", 33, "2109876543", "barbara@gmail.com", "AB-", "89 West Avenue, City"));
    }
}
