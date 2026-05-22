package algorithm;

import model.Appointment;
import model.Doctor;
import model.Patient;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Provides manual search algorithms used to query HMS records.
 * Author: HMS Project Team
 * Date: 2026-05-22
 */
public final class SearchAlgorithms {
    private SearchAlgorithms() {}

    /**
     * Linear Search for patients by ID or name.
     * Time complexity: O(n), because each patient may need to be checked once.
     * Space complexity: O(1) for ID search and O(k) for name matches returned.
     * It is used because patient search can be partial and does not require pre-sorted data.
     * Optimization: maintain a HashMap by ID for O(1) exact ID lookup in a larger production system.
     */
    public static Optional<Patient> linearSearchPatientById(List<Patient> patients, String id) {
        for (Patient patient : patients) {
            if (patient.getId().equalsIgnoreCase(id)) {
                return Optional.of(patient);
            }
        }
        return Optional.empty();
    }

    /**
     * Searches patients by partial name using linear search.
     */
    public static List<Patient> linearSearchPatientsByName(List<Patient> patients, String name) {
        List<Patient> matches = new ArrayList<>();
        for (Patient patient : patients) {
            if (patient.getName().toLowerCase().contains(name.toLowerCase())) {
                matches.add(patient);
            }
        }
        return matches;
    }

    /**
     * Binary Search for doctors by ID after sorting by ID.
     * Time complexity: O(log n) after the list is sorted. Sorting itself costs O(n log n) here.
     * Space complexity: O(n), because this method copies the list before sorting to avoid altering the UI order.
     * It is used for exact doctor ID lookups where ordered data lets us eliminate half the search range each step.
     * Optimization: keep the service list permanently sorted by ID, or store doctors in a TreeMap.
     */
    public static Optional<Doctor> binarySearchDoctorById(List<Doctor> doctors, String id) {
        List<Doctor> sorted = new ArrayList<>(doctors);
        sorted.sort(Comparator.comparing(Doctor::getId, String.CASE_INSENSITIVE_ORDER));
        int low = 0;
        int high = sorted.size() - 1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            int compare = sorted.get(mid).getId().compareToIgnoreCase(id);
            if (compare == 0) {
                return Optional.of(sorted.get(mid));
            }
            if (compare < 0) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return Optional.empty();
    }

    /**
     * Linear Search for appointments by date or status.
     * Time complexity: O(n), because appointments are checked one by one.
     * Space complexity: O(k), where k is the number of matching appointments returned.
     * It is used because staff often filter by flexible status/date values and the data set is small.
     * Optimization: index appointments by date and status for faster repeated reports.
     */
    public static List<Appointment> linearSearchAppointments(List<Appointment> appointments, LocalDate date, String status) {
        List<Appointment> matches = new ArrayList<>();
        for (Appointment appointment : appointments) {
            boolean dateMatches = date == null || appointment.getDate().equals(date);
            boolean statusMatches = status == null || status.isBlank() || appointment.getStatus().equalsIgnoreCase(status);
            if (dateMatches && statusMatches) {
                matches.add(appointment);
            }
        }
        return matches;
    }
}
