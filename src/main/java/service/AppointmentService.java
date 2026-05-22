package service;

import algorithm.SearchAlgorithms;
import algorithm.SortAlgorithms;
import file.CSVHandler;
import model.Appointment;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages appointment records, booking checks, linked deletes, and CSV persistence.
 * Author: HMS Project Team
 * Date: 2026-05-22
 */
public class AppointmentService {
    private final CSVHandler<Appointment> csvHandler;
    private final List<Appointment> appointments = new ArrayList<>();
    private DoctorScheduleService scheduleService;

    public AppointmentService() {
        this(Path.of("data", "appointments.csv"));
    }

    public AppointmentService(Path path) {
        boolean firstRun = !Files.exists(path);
        csvHandler = new CSVHandler<>(path,
                new String[]{"AppointmentID", "PatientID", "PatientName", "DoctorID", "DoctorName", "Date", "Time", "Department", "Status", "Phone", "Email", "Notes"},
                Appointment::fromCsvRow);
        load();
        if (firstRun && appointments.isEmpty()) {
            seed();
            save();
        }
    }

    public void addAppointment(Appointment appointment) {
        appointments.add(appointment);
        save();
    }

    public void setScheduleService(DoctorScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    public boolean bookAppointment(Appointment appointment) {
        if (scheduleService != null && !scheduleService.isDoctorAvailable(appointment.getDoctorId(), appointment.getDate(), appointment.getTime())) {
            return false;
        }
        addAppointment(appointment);
        return true;
    }

    public boolean updateAppointment(String id, Appointment updated) {
        for (int i = 0; i < appointments.size(); i++) {
            if (appointments.get(i).getId().equalsIgnoreCase(id)) {
                appointments.set(i, updated);
                save();
                return true;
            }
        }
        return false;
    }

    public boolean deleteAppointment(String id) {
        boolean removed = appointments.removeIf(appointment -> appointment.getId().equalsIgnoreCase(id));
        if (removed) {
            save();
            System.out.println("[INFO] Appointment " + id + " deleted successfully");
        }
        return removed;
    }

    public boolean deleteAppointmentById(String id) {
        return deleteAppointment(id);
    }

    public boolean hasAppointmentsForPatient(String patientId) {
        return appointments.stream().anyMatch(appointment -> appointment.getPatientId().equalsIgnoreCase(patientId));
    }

    public boolean hasAppointmentsForDoctor(String doctorId) {
        return appointments.stream().anyMatch(appointment -> appointment.getDoctorId().equalsIgnoreCase(doctorId));
    }

    public int deleteAppointmentsForPatient(String patientId) {
        int before = appointments.size();
        appointments.removeIf(appointment -> appointment.getPatientId().equalsIgnoreCase(patientId));
        int removed = before - appointments.size();
        if (removed > 0) {
            save();
            System.out.println("[INFO] Removed " + removed + " appointment(s) linked to patient " + patientId);
        }
        return removed;
    }

    public int deleteAppointmentsForDoctor(String doctorId) {
        int before = appointments.size();
        appointments.removeIf(appointment -> appointment.getDoctorId().equalsIgnoreCase(doctorId));
        int removed = before - appointments.size();
        if (removed > 0) {
            save();
            System.out.println("[INFO] Removed " + removed + " appointment(s) linked to doctor " + doctorId);
        }
        return removed;
    }

    public List<Appointment> search(LocalDate date, String status) {
        return SearchAlgorithms.linearSearchAppointments(appointments, date, status);
    }

    public List<Appointment> searchText(String text) {
        String lower = text.toLowerCase();
        List<Appointment> matches = new ArrayList<>();
        for (Appointment appointment : appointments) {
            if (appointment.getId().toLowerCase().contains(lower)
                    || appointment.getPatientName().toLowerCase().contains(lower)
                    || appointment.getDoctorName().toLowerCase().contains(lower)
                    || appointment.getDepartment().toLowerCase().contains(lower)
                    || appointment.getStatus().toLowerCase().contains(lower)) {
                matches.add(appointment);
            }
        }
        return matches;
    }

    public List<Appointment> getAllAppointments() {
        return new ArrayList<>(appointments);
    }

    public List<Appointment> sortByDate() {
        List<Appointment> copy = getAllAppointments();
        SortAlgorithms.insertionSortAppointmentsByDate(copy);
        return copy;
    }

    public List<Appointment> sortByDateThenId() {
        List<Appointment> copy = getAllAppointments();
        SortAlgorithms.insertionSortAppointmentsByDateThenId(copy);
        return copy;
    }

    public long countToday() {
        LocalDate today = LocalDate.now();
        return appointments.stream().filter(appointment -> appointment.getDate().equals(today)).count();
    }

    public long countByStatus(String status) {
        return appointments.stream().filter(appointment -> appointment.getStatus().equalsIgnoreCase(status)).count();
    }

    public void load() {
        appointments.clear();
        appointments.addAll(csvHandler.load());
        boolean migrated = false;
        for (Appointment appointment : appointments) {
            if ("Pending".equalsIgnoreCase(appointment.getStatus())) {
                appointment.setStatus("Scheduled");
                migrated = true;
            }
        }
        if (migrated) {
            save();
        }
    }

    public void save() {
        csvHandler.save(appointments);
        System.out.println("[INFO] Data saved successfully: " + csvHandler.getFilePath());
        DataChangeNotifier.notifyDataChanged();
    }

    private void seed() {
        LocalDate date = LocalDate.of(2024, 5, 23);
        appointments.add(new Appointment("APT001", "P001", "John Doe", "D001", "Dr. Smith", date, LocalTime.of(10, 30), "Cardiology", "Completed", "9876543210", "johndoe@gmail.com"));
        appointments.add(new Appointment("APT002", "P002", "Mary Jane", "D002", "Dr. Brown", date, LocalTime.of(11, 0), "Neurology", "Scheduled", "8765432109", "maryjane@gmail.com"));
        appointments.add(new Appointment("APT003", "P003", "Robert William", "D003", "Dr. Wilson", date, LocalTime.of(11, 30), "Orthopedics", "Cancelled", "7654321098", "robertw@gmail.com"));
        appointments.add(new Appointment("APT004", "P004", "Patricia Davis", "D004", "Dr. Anderson", date, LocalTime.of(14, 0), "Pediatrics", "Completed", "6543210987", "patricia@gmail.com"));
        appointments.add(new Appointment("APT005", "P005", "Michael Lee", "D005", "Dr. Taylor", date, LocalTime.of(14, 30), "Cardiology", "Scheduled", "5432109876", "michael@gmail.com"));
    }
}
