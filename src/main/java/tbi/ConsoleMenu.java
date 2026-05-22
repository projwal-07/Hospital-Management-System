package tbi;

import model.Appointment;
import model.Doctor;
import model.Patient;
import service.HospitalContext;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/**
 * Text-based interface for HMS. It exposes CRUD, search, sort, and report features
 * using the same services and CSV files as the Swing GUI.
 * Author: HMS Project Team
 * Date: 2026-05-22
 */
public class ConsoleMenu {
    private final HospitalContext context;
    private final Scanner scanner;

    /**
     * Creates a console menu connected to the shared hospital backend context.
     */
    public ConsoleMenu(HospitalContext context, Scanner scanner) {
        this.context = context;
        this.scanner = scanner;
    }

    /**
     * Starts the main text-based menu loop.
     */
    public void start() {
        while (true) {
            System.out.println("\nMain Menu:");
            System.out.println("1. Patient Management");
            System.out.println("2. Doctor Management");
            System.out.println("3. Appointment Management");
            System.out.println("4. Reports");
            System.out.println("5. Search");
            System.out.println("6. Sort");
            System.out.println("7. Exit");
            System.out.print("Enter choice: ");
            switch (scanner.nextLine().trim()) {
                case "1" -> patients();
                case "2" -> doctors();
                case "3" -> appointments();
                case "4" -> reports();
                case "5" -> search();
                case "6" -> sort();
                case "7" -> { return; }
                default -> System.out.println("Invalid choice. Please enter a number from 1 to 7.");
            }
        }
    }

    /**
     * Shows patient CRUD options.
     */
    private void patients() {
        printSection("Patient Management");
        System.out.println("1. Add Patient");
        System.out.println("2. Edit Patient");
        System.out.println("3. Delete Patient");
        System.out.println("4. View All Patients");
        System.out.println("5. Search Patients");
        System.out.print("Enter choice: ");
        switch (scanner.nextLine().trim()) {
            case "1" -> {
                Patient patient = readPatient(null);
                if (patient != null) {
                    context.patients().addPatient(patient);
                    System.out.println("Patient added successfully.");
                }
            }
            case "2" -> {
                String id = readRequired("Patient ID to edit");
                if (context.patients().searchById(id).isEmpty()) {
                    System.out.println("Patient not found.");
                    return;
                }
                Patient updated = readPatient(id);
                if (updated != null && context.patients().updatePatient(id, updated)) {
                    System.out.println("Patient updated successfully.");
                }
            }
            case "3" -> {
                String id = readRequired("Patient ID to delete");
                int linked = context.appointments().deleteAppointmentsForPatient(id);
                boolean deleted = context.patients().deletePatient(id);
                System.out.println(deleted ? "Patient deleted successfully. Linked appointments removed: " + linked : "Patient not found.");
            }
            case "4" -> printPatients(context.patients().getAllPatients());
            case "5" -> {
                String query = readRequired("Name search");
                printPatients(context.patients().searchByName(query));
            }
            default -> System.out.println("Invalid choice.");
        }
    }

    /**
     * Reads and validates patient input from the console.
     */
    private Patient readPatient(String existingId) {
        String id = existingId == null ? readRequired("ID") : defaultValue(readOptional("ID [" + existingId + "]"), existingId);
        String name = readRequired("Name");
        String gender = readRequired("Gender");
        Integer age = readInt("Age", 1, 150);
        if (age == null) return null;
        String phone = readPhone();
        if (phone == null) return null;
        String email = readOptional("Email");
        if (!email.isBlank() && !isEmail(email)) {
            System.out.println("Invalid email address.");
            return null;
        }
        String blood = readOptional("Blood Group");
        String address = readRequired("Address");
        return new Patient(id, name, gender, age, phone, email, blood, address);
    }

    /**
     * Shows doctor CRUD options.
     */
    private void doctors() {
        printSection("Doctor Management");
        System.out.println("1. Add Doctor");
        System.out.println("2. Edit Doctor");
        System.out.println("3. Delete Doctor");
        System.out.println("4. View All Doctors");
        System.out.println("5. Search Doctors");
        System.out.print("Enter choice: ");
        switch (scanner.nextLine().trim()) {
            case "1" -> {
                Doctor doctor = readDoctor(null);
                if (doctor != null) {
                    System.out.println(context.doctors().addDoctor(doctor) ? "Doctor added successfully." : "Doctor ID already exists.");
                }
            }
            case "2" -> {
                String id = readRequired("Doctor ID to edit");
                if (context.doctors().searchById(id).isEmpty()) {
                    System.out.println("Doctor not found.");
                    return;
                }
                Doctor updated = readDoctor(id);
                if (updated != null && context.doctors().updateDoctor(id, updated)) {
                    System.out.println("Doctor updated successfully.");
                }
            }
            case "3" -> {
                String id = readRequired("Doctor ID to delete");
                int linked = context.appointments().deleteAppointmentsForDoctor(id);
                boolean deleted = context.doctors().deleteDoctor(id);
                System.out.println(deleted ? "Doctor deleted successfully. Linked appointments removed: " + linked : "Doctor not found.");
            }
            case "4" -> printDoctors(context.doctors().getAllDoctors());
            case "5" -> {
                String query = readRequired("Search text");
                printDoctors(context.doctors().searchByText(query));
            }
            default -> System.out.println("Invalid choice.");
        }
    }

    /**
     * Reads and validates doctor input from the console.
     */
    private Doctor readDoctor(String existingId) {
        String id = existingId == null ? readRequired("ID") : defaultValue(readOptional("ID [" + existingId + "]"), existingId);
        String name = readRequired("Name");
        String specialization = readRequired("Specialization");
        Integer experience = readInt("Experience", 0, 80);
        if (experience == null) return null;
        String phone = readPhone();
        if (phone == null) return null;
        String email = readRequired("Email");
        if (!isEmail(email)) {
            System.out.println("Invalid email address.");
            return null;
        }
        String availability = defaultValue(readOptional("Availability"), "Active");
        return new Doctor(id, name, specialization, experience, phone, email, availability);
    }

    /**
     * Shows appointment CRUD options.
     */
    private void appointments() {
        printSection("Appointment Management");
        System.out.println("1. Add Appointment");
        System.out.println("2. Edit Appointment");
        System.out.println("3. Delete Appointment");
        System.out.println("4. View All Appointments");
        System.out.println("5. Search Appointments");
        System.out.print("Enter choice: ");
        switch (scanner.nextLine().trim()) {
            case "1" -> {
                Appointment appointment = readAppointment(null);
                if (appointment != null) {
                    context.appointments().addAppointment(appointment);
                    System.out.println("Appointment added successfully.");
                }
            }
            case "2" -> {
                String id = readRequired("Appointment ID to edit");
                Appointment updated = readAppointment(id);
                if (updated != null) {
                    System.out.println(context.appointments().updateAppointment(id, updated) ? "Appointment updated successfully." : "Appointment not found.");
                }
            }
            case "3" -> {
                String id = readRequired("Appointment ID to delete");
                System.out.println(context.appointments().deleteAppointment(id) ? "Appointment deleted successfully." : "Appointment not found.");
            }
            case "4" -> printAppointments(context.appointments().getAllAppointments());
            case "5" -> {
                String query = readRequired("Search text");
                printAppointments(context.appointments().searchText(query));
            }
            default -> System.out.println("Invalid choice.");
        }
    }

    /**
     * Reads and validates appointment input from the console.
     */
    private Appointment readAppointment(String existingId) {
        String id = existingId == null ? readRequired("ID") : defaultValue(readOptional("ID [" + existingId + "]"), existingId);
        String patient = readRequired("Patient Name");
        String doctor = readRequired("Doctor Name");
        LocalDate date = readDate("Date yyyy-MM-dd");
        if (date == null) return null;
        LocalTime time = readTime("Time HH:mm");
        if (time == null) return null;
        String department = readRequired("Department");
        String status = defaultValue(readOptional("Status [Scheduled]"), "Scheduled");
        return new Appointment(id, patient, doctor, date, time, department, status);
    }

    /**
     * Prints summary counts.
     */
    private void reports() {
        printSection("HMS Summary Report");
        System.out.printf("%-28s : %d%n", "Total Patients", context.patients().getAllPatients().size());
        System.out.printf("%-28s : %d%n", "Total Doctors", context.doctors().getAllDoctors().size());
        System.out.printf("%-28s : %d%n", "Total Appointments", context.appointments().getAllAppointments().size());
        System.out.println("---------------------------------");
        System.out.printf("%-28s : %d%n", "Completed Appointments", context.appointments().countByStatus("Completed"));
        System.out.printf("%-28s : %d%n", "Scheduled Appointments", context.appointments().countByStatus("Scheduled"));
        System.out.printf("%-28s : %d%n", "Cancelled Appointments", context.appointments().countByStatus("Cancelled"));
    }

    /**
     * Runs a global text search across all major record types.
     */
    private void search() {
        printSection("Global Search");
        String query = readRequired("Global search text");
        System.out.println("\nSearch Result: Patients");
        printPatients(context.patients().searchByName(query));
        System.out.println("\nSearch Result: Doctors");
        printDoctors(context.doctors().searchByText(query));
        System.out.println("\nSearch Result: Appointments");
        printAppointments(context.appointments().searchText(query));
    }

    /**
     * Shows sorted data using manual algorithms.
     */
    private void sort() {
        printSection("Sort Records");
        System.out.println("1. Patients by name");
        System.out.println("2. Patients by name + ID");
        System.out.println("3. Doctors by specialization");
        System.out.println("4. Doctors by specialization + name");
        System.out.println("5. Appointments by date");
        System.out.println("6. Appointments by date + ID");
        System.out.print("Enter choice: ");
        switch (scanner.nextLine().trim()) {
            case "1" -> printPatients(context.patients().sortByName());
            case "2" -> printPatients(context.patients().sortByNameThenId());
            case "3" -> printDoctors(context.doctors().sortBySpecialization());
            case "4" -> printDoctors(context.doctors().sortDoctorsBySpecializationThenName());
            case "5" -> printAppointments(context.appointments().sortByDate());
            case "6" -> printAppointments(context.appointments().sortByDateThenId());
            default -> System.out.println("Invalid choice.");
        }
    }

    /**
     * Displays patients or a clear not-found message.
     */
    private void printPatients(List<Patient> patients) {
        if (patients.isEmpty()) {
            System.out.println("No patient records found.");
            return;
        }
        System.out.printf("%-8s %-22s %-10s %-5s %-13s %-26s %-12s %-35s%n",
                "ID", "Name", "Gender", "Age", "Phone", "Email", "Blood Group", "Address");
        System.out.println("-".repeat(140));
        patients.forEach(p -> System.out.printf("%-8s %-22s %-10s %-5d %-13s %-26s %-12s %-35s%n",
                p.getId(), p.getName(), p.getGender(), p.getAge(), p.getPhone(), p.getEmail(), p.getBloodGroup(), p.getAddress()));
    }

    /**
     * Displays doctors or a clear not-found message.
     */
    private void printDoctors(List<Doctor> doctors) {
        if (doctors.isEmpty()) {
            System.out.println("No doctor records found.");
            return;
        }
        System.out.printf("%-8s %-20s %-18s %-12s %-13s %-26s %-14s%n",
                "ID", "Name", "Specialization", "Experience", "Phone", "Email", "Availability");
        System.out.println("-".repeat(115));
        doctors.forEach(d -> System.out.printf("%-8s %-20s %-18s %-12s %-13s %-26s %-14s%n",
                d.getId(), d.getName(), d.getSpecialization(), d.getExperience() + " years", d.getPhone(), d.getEmail(), d.getAvailability()));
    }

    /**
     * Displays appointments or a clear not-found message.
     */
    private void printAppointments(List<Appointment> appointments) {
        if (appointments.isEmpty()) {
            System.out.println("No appointment records found.");
            return;
        }
        System.out.printf("%-10s %-22s %-20s %-12s %-8s %-18s %-12s%n",
                "ID", "Patient Name", "Doctor Name", "Date", "Time", "Department", "Status");
        System.out.println("-".repeat(110));
        appointments.forEach(a -> System.out.printf("%-10s %-22s %-20s %-12s %-8s %-18s %-12s%n",
                a.getId(), a.getPatientName(), a.getDoctorName(), a.getDate(), a.getTime(), a.getDepartment(), a.getStatus()));
    }

    /**
     * Prints a consistent heading for every TBI section.
     */
    private void printSection(String title) {
        System.out.println();
        System.out.println("=================================");
        System.out.println(title);
        System.out.println("=================================");
    }

    /**
     * Reads a required text value and repeats until non-empty input is given.
     */
    private String readRequired(String label) {
        while (true) {
            System.out.print(label + ": ");
            String value = scanner.nextLine().trim();
            if (!value.isBlank()) return value;
            System.out.println(label + " cannot be empty.");
        }
    }

    /**
     * Reads an optional text value.
     */
    private String readOptional(String label) {
        System.out.print(label + ": ");
        return scanner.nextLine().trim();
    }

    /**
     * Reads an integer safely without allowing invalid text input to crash the program.
     */
    private Integer readInt(String label, int min, int max) {
        while (true) {
            String value = readRequired(label);
            try {
                int number = Integer.parseInt(value);
                if (number < min || number > max) {
                    System.out.println(label + " must be between " + min + " and " + max + ".");
                    continue;
                }
                return number;
            } catch (NumberFormatException ex) {
                System.out.println("Invalid number. Please enter digits only.");
            }
        }
    }

    /**
     * Reads a yyyy-MM-dd date safely.
     */
    private LocalDate readDate(String label) {
        while (true) {
            String value = readRequired(label);
            try {
                return LocalDate.parse(value);
            } catch (DateTimeParseException ex) {
                System.out.println("Invalid date. Use yyyy-MM-dd format.");
            }
        }
    }

    /**
     * Reads a HH:mm time safely.
     */
    private LocalTime readTime(String label) {
        while (true) {
            String value = readRequired(label);
            try {
                return LocalTime.parse(value);
            } catch (DateTimeParseException ex) {
                System.out.println("Invalid time. Use HH:mm format.");
            }
        }
    }

    /**
     * Reads and validates a 10-digit phone number.
     */
    private String readPhone() {
        String phone = readRequired("Phone");
        if (!phone.matches("\\d{10}")) {
            System.out.println("Invalid phone number. Phone must be 10 digits.");
            return null;
        }
        return phone;
    }

    /**
     * Performs a simple email validation suitable for this assessment project.
     */
    private boolean isEmail(String value) {
        return value.contains("@") && value.contains(".");
    }

    /**
     * Uses a fallback value when optional input is blank.
     */
    private String defaultValue(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }
}
