package model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class Appointment implements CsvRecord {
    private String id;
    private String patientId;
    private String patientName;
    private String doctorId;
    private String doctorName;
    private LocalDate date;
    private LocalTime time;
    private String department;
    private String status;
    private String phone;
    private String email;
    private String notes;

    public Appointment(String id, String patientName, String doctorName, LocalDate date, LocalTime time, String department, String status) {
        this(id, "", patientName, "", doctorName, date, time, department, status, "", "", "");
    }

    public Appointment(String id, String patientId, String patientName, String doctorId, String doctorName,
                       LocalDate date, LocalTime time, String department, String status, String phone, String email) {
        this(id, patientId, patientName, doctorId, doctorName, date, time, department, status, phone, email, "");
    }

    public Appointment(String id, String patientId, String patientName, String doctorId, String doctorName,
                       LocalDate date, LocalTime time, String department, String status, String phone, String email, String notes) {
        this.id = id;
        this.patientId = patientId;
        this.patientName = patientName;
        this.doctorId = doctorId;
        this.doctorName = doctorName;
        this.date = date;
        this.time = time;
        this.department = department;
        this.status = status;
        this.phone = phone;
        this.email = email;
        this.notes = notes;
    }

    public static Appointment fromCsvRow(String[] row) {
        if (row.length >= 12) {
            return new Appointment(row[0], row[1], row[2], row[3], row[4], parseDate(row[5]), parseTime(row[6]), row[7], row[8], row[9], row[10], row[11]);
        }
        if (row.length >= 11) {
            return new Appointment(row[0], row[1], row[2], row[3], row[4], parseDate(row[5]), parseTime(row[6]), row[7], row[8], row[9], row[10]);
        }
        return new Appointment(row[0], "", row[1], "", row[2], parseDate(row[3]), parseTime(row[4]), row[5], row[6], "", "");
    }

    @Override
    public String[] toCsvRow() {
        return new String[]{id, patientId, patientName, doctorId, doctorName, date.toString(), time.toString(), department, status, phone, email, notes};
    }

    private static LocalDate parseDate(String value) {
        if (value.contains("-") && value.length() == 10 && value.charAt(2) == '-') {
            return LocalDate.parse(value, DateTimeFormatter.ofPattern("dd-MM-yyyy"));
        }
        return LocalDate.parse(value);
    }

    private static LocalTime parseTime(String value) {
        String trimmed = value.trim();
        if (trimmed.toUpperCase().contains("AM") || trimmed.toUpperCase().contains("PM")) {
            return LocalTime.parse(trimmed.toUpperCase(), DateTimeFormatter.ofPattern("hh:mm a"));
        }
        return LocalTime.parse(trimmed);
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getPatientId() { return patientId; }
    public void setPatientId(String patientId) { this.patientId = patientId; }
    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }
    public String getDoctorId() { return doctorId; }
    public void setDoctorId(String doctorId) { this.doctorId = doctorId; }
    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public LocalTime getTime() { return time; }
    public void setTime(LocalTime time) { this.time = time; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
