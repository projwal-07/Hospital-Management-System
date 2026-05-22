package service;

import algorithm.SearchAlgorithms;
import algorithm.SortAlgorithms;
import file.CSVHandler;
import model.Doctor;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Manages doctor records, validation lookups, sorting, searching, and CSV persistence.
 * Author: HMS Project Team
 * Date: 2026-05-22
 */
public class DoctorService {
    private final CSVHandler<Doctor> csvHandler;
    private final List<Doctor> doctors = new ArrayList<>();

    public DoctorService() {
        this(Path.of("data", "doctors.csv"));
    }

    public DoctorService(Path path) {
        boolean firstRun = !Files.exists(path);
        csvHandler = new CSVHandler<>(path,
                new String[]{"DoctorID", "Name", "Gender", "DateOfBirth", "Phone", "Email", "Experience",
                        "Specialization", "Department", "Qualification", "LicenseNumber", "RegistrationNumber",
                        "ConsultationFee", "JoiningDate", "Status", "WorkingDays", "StartTime", "EndTime",
                        "BreakStart", "BreakEnd", "SlotDuration", "UnitNo", "BuildingFloor", "StreetName",
                        "City", "State", "PostalCode", "Country"},
                Doctor::fromCsvRow);
        load();
        if (firstRun && doctors.isEmpty()) {
            seed();
            save();
        }
    }

    public boolean addDoctor(Doctor doctor) {
        if (doctorIdExists(doctor.getId()) || licenseNumberExists(doctor.getLicenseNumber())
                || registrationNumberExists(doctor.getRegistrationNumber())) {
            return false;
        }
        doctors.add(doctor);
        save();
        return true;
    }

    public boolean updateDoctor(Doctor updated) {
        return updateDoctor(updated.getId(), updated);
    }

    public boolean updateDoctor(String id, Doctor updated) {
        for (int i = 0; i < doctors.size(); i++) {
            if (doctors.get(i).getId().equalsIgnoreCase(id)) {
                doctors.set(i, updated);
                save();
                return true;
            }
        }
        return false;
    }

    public boolean deleteDoctor(String id) {
        boolean removed = doctors.removeIf(doctor -> doctor.getId().equalsIgnoreCase(id));
        if (removed) {
            save();
            System.out.println("[INFO] Doctor " + id + " deleted successfully");
        }
        return removed;
    }

    public boolean deleteDoctorById(String id) {
        return deleteDoctor(id);
    }

    public Optional<Doctor> searchById(String id) {
        return SearchAlgorithms.binarySearchDoctorById(doctors, id);
    }

    public Doctor getDoctorById(String doctorId) {
        return searchById(doctorId).orElse(null);
    }

    public List<Doctor> searchByText(String query) {
        String lower = query.toLowerCase();
        List<Doctor> matches = new ArrayList<>();
        for (Doctor doctor : doctors) {
            if (doctor.getName().toLowerCase().contains(lower)
                    || doctor.getSpecialization().toLowerCase().contains(lower)
                    || doctor.getId().toLowerCase().contains(lower)) {
                matches.add(doctor);
            }
        }
        return matches;
    }

    public List<Doctor> getAllDoctors() {
        return new ArrayList<>(doctors);
    }

    public boolean doctorIdExists(String doctorId) {
        return doctors.stream().anyMatch(doctor -> doctor.getId().equalsIgnoreCase(doctorId));
    }

    public boolean licenseNumberExists(String licenseNumber) {
        if (licenseNumber == null || licenseNumber.isBlank()) return false;
        return doctors.stream().anyMatch(doctor -> licenseNumber.equalsIgnoreCase(doctor.getLicenseNumber()));
    }

    public boolean registrationNumberExists(String registrationNumber) {
        if (registrationNumber == null || registrationNumber.isBlank()) return false;
        return doctors.stream().anyMatch(doctor -> registrationNumber.equalsIgnoreCase(doctor.getRegistrationNumber()));
    }

    public String generateNextDoctorId() {
        int max = doctors.stream()
                .map(Doctor::getId)
                .filter(id -> id != null && id.matches("D\\d+"))
                .mapToInt(id -> Integer.parseInt(id.substring(1)))
                .max().orElse(0);
        return String.format("D%03d", max + 1);
    }

    public List<Doctor> searchDoctors(String keyword) {
        return searchByText(keyword);
    }

    public List<Doctor> sortDoctorsByName() {
        List<Doctor> copy = getAllDoctors();
        copy.sort(Comparator.comparing(Doctor::getName, String.CASE_INSENSITIVE_ORDER));
        return copy;
    }

    public List<Doctor> sortDoctorsBySpecialization() {
        return sortBySpecialization();
    }

    public List<Doctor> sortDoctorsBySpecializationThenName() {
        List<Doctor> copy = getAllDoctors();
        SortAlgorithms.selectionSortDoctorsBySpecializationThenName(copy);
        return copy;
    }

    public List<Doctor> filterDoctorsByStatus(String status) {
        if (status == null || status.isBlank() || "All".equalsIgnoreCase(status)) {
            return getAllDoctors();
        }
        List<Doctor> matches = new ArrayList<>();
        for (Doctor doctor : doctors) {
            if (status.equalsIgnoreCase(doctor.getStatus())) {
                matches.add(doctor);
            }
        }
        return matches;
    }

    public List<Doctor> sortBySpecialization() {
        List<Doctor> copy = getAllDoctors();
        SortAlgorithms.selectionSortDoctorsBySpecialization(copy);
        return copy;
    }

    public void load() {
        doctors.clear();
        doctors.addAll(csvHandler.load());
    }

    public void save() {
        csvHandler.save(doctors);
        System.out.println("[INFO] Data saved successfully: " + csvHandler.getFilePath());
        DataChangeNotifier.notifyDataChanged();
    }

    private void seed() {
        doctors.add(new Doctor("D001", "Dr. Smith", "Cardiology", 10, "9871112222", "smith@hms.com", "Yes"));
        doctors.add(new Doctor("D002", "Dr. Brown", "Neurology", 8, "9872223333", "brown@hms.com", "Yes"));
        doctors.add(new Doctor("D003", "Dr. Wilson", "Orthopedics", 12, "9873334444", "wilson@hms.com", "Yes"));
        doctors.add(new Doctor("D004", "Dr. Anderson", "Pediatrics", 6, "9874445555", "anderson@hms.com", "Yes"));
        doctors.add(new Doctor("D005", "Dr. Taylor", "Cardiology", 9, "9875556666", "taylor@hms.com", "Yes"));
    }
}
