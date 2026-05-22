package algorithm;

import model.Appointment;
import model.Doctor;
import model.Patient;

import java.util.List;

/**
 * Provides manual sorting algorithms used by the HMS services and console menu.
 * Author: HMS Project Team
 * Date: 2026-05-22
 */
public final class SortAlgorithms {
    private SortAlgorithms() {}

    /**
     * Bubble Sort: sorts patients by name by repeatedly swapping adjacent records that are out of order.
     * Best case: O(n) when the list is already sorted because the swapped flag stops early.
     * Average case: O(n^2). Worst case: O(n^2) when records are in reverse order.
     * Space complexity: O(1). It was chosen because it is simple to demonstrate and works well for small
     * university demo data sets where clarity is more important than raw speed.
     */
    public static void bubbleSortPatientsByName(List<Patient> patients) {
        for (int i = 0; i < patients.size() - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < patients.size() - i - 1; j++) {
                if (patients.get(j).getName().compareToIgnoreCase(patients.get(j + 1).getName()) > 0) {
                    Patient temp = patients.get(j);
                    patients.set(j, patients.get(j + 1));
                    patients.set(j + 1, temp);
                    swapped = true;
                }
            }
            if (!swapped) {
                return;
            }
        }
    }

    /**
     * Bubble Sort variant that sorts patients by name and then patient ID when names match.
     */
    public static void bubbleSortPatientsByNameThenId(List<Patient> patients) {
        for (int i = 0; i < patients.size() - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < patients.size() - i - 1; j++) {
                Patient left = patients.get(j);
                Patient right = patients.get(j + 1);
                int compare = left.getName().compareToIgnoreCase(right.getName());
                if (compare == 0) {
                    compare = left.getId().compareToIgnoreCase(right.getId());
                }
                if (compare > 0) {
                    patients.set(j, right);
                    patients.set(j + 1, left);
                    swapped = true;
                }
            }
            if (!swapped) return;
        }
    }

    /**
     * Selection Sort: sorts doctors by specialization by selecting the smallest specialization each pass.
     * Best, average, and worst case: O(n^2), because it always scans the unsorted part of the list.
     * Space complexity: O(1). It was chosen because doctor lists are usually moderate in this demo and the
     * algorithm makes the "select minimum then place it" idea easy to explain in assessment.
     */
    public static void selectionSortDoctorsBySpecialization(List<Doctor> doctors) {
        for (int i = 0; i < doctors.size() - 1; i++) {
            int minIndex = i;
            for (int j = i + 1; j < doctors.size(); j++) {
                if (doctors.get(j).getSpecialization().compareToIgnoreCase(doctors.get(minIndex).getSpecialization()) < 0) {
                    minIndex = j;
                }
            }
            Doctor temp = doctors.get(i);
            doctors.set(i, doctors.get(minIndex));
            doctors.set(minIndex, temp);
        }
    }

    /**
     * Selection Sort variant that sorts doctors by specialization and then doctor name.
     */
    public static void selectionSortDoctorsBySpecializationThenName(List<Doctor> doctors) {
        for (int i = 0; i < doctors.size() - 1; i++) {
            int minIndex = i;
            for (int j = i + 1; j < doctors.size(); j++) {
                Doctor candidate = doctors.get(j);
                Doctor currentMin = doctors.get(minIndex);
                int compare = candidate.getSpecialization().compareToIgnoreCase(currentMin.getSpecialization());
                if (compare == 0) {
                    compare = candidate.getName().compareToIgnoreCase(currentMin.getName());
                }
                if (compare < 0) {
                    minIndex = j;
                }
            }
            Doctor temp = doctors.get(i);
            doctors.set(i, doctors.get(minIndex));
            doctors.set(minIndex, temp);
        }
    }

    /**
     * Insertion Sort: sorts appointments by date by inserting each appointment into its correct position.
     * Best case: O(n) when appointments are already ordered by date.
     * Average and worst case: O(n^2). Space complexity: O(1).
     * It was chosen because appointment data is often nearly sorted as new bookings are added by date,
     * making insertion sort a practical teaching example for this module.
     */
    public static void insertionSortAppointmentsByDate(List<Appointment> appointments) {
        for (int i = 1; i < appointments.size(); i++) {
            Appointment key = appointments.get(i);
            int j = i - 1;
            while (j >= 0 && appointments.get(j).getDate().compareTo(key.getDate()) > 0) {
                appointments.set(j + 1, appointments.get(j));
                j--;
            }
            appointments.set(j + 1, key);
        }
    }

    /**
     * Insertion Sort variant that sorts appointments by date and then appointment ID.
     */
    public static void insertionSortAppointmentsByDateThenId(List<Appointment> appointments) {
        for (int i = 1; i < appointments.size(); i++) {
            Appointment key = appointments.get(i);
            int j = i - 1;
            while (j >= 0 && compareAppointmentDateThenId(appointments.get(j), key) > 0) {
                appointments.set(j + 1, appointments.get(j));
                j--;
            }
            appointments.set(j + 1, key);
        }
    }

    private static int compareAppointmentDateThenId(Appointment left, Appointment right) {
        int compare = left.getDate().compareTo(right.getDate());
        if (compare == 0) {
            compare = left.getId().compareToIgnoreCase(right.getId());
        }
        return compare;
    }
}
