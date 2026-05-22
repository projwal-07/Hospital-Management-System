package service;

import model.Appointment;
import model.Doctor;
import model.TimeSlot;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DoctorScheduleService {
    private final DoctorService doctorService;
    private final AppointmentService appointmentService;

    public DoctorScheduleService(DoctorService doctorService, AppointmentService appointmentService) {
        this.doctorService = doctorService;
        this.appointmentService = appointmentService;
    }

    public List<TimeSlot> generateSlotsForDoctor(String doctorId, LocalDate date) {
        Optional<Doctor> found = doctorService.searchById(doctorId);
        if (found.isEmpty()) {
            return List.of();
        }
        Doctor doctor = found.get();
        List<TimeSlot> slots = new ArrayList<>();
        LocalTime start = doctor.getStartTime();
        LocalTime end = doctor.getEndTime();
        int duration = doctor.getSlotDuration();
        if (!"Active".equalsIgnoreCase(doctor.getStatus())) {
            while (start.isBefore(end)) {
                LocalTime slotEnd = start.plusMinutes(duration);
                if (slotEnd.isAfter(end)) slotEnd = end;
                slots.add(new TimeSlot(start, slotEnd, "On Leave".equalsIgnoreCase(doctor.getStatus()) ? "On Leave" : "Off Duty"));
                start = slotEnd;
            }
            return slots;
        }

        while (start.isBefore(end)) {
            LocalTime slotEnd = start.plusMinutes(duration);
            if (slotEnd.isAfter(end)) {
                slotEnd = end;
            }
            String status;
            if (!worksOn(doctor, date.getDayOfWeek())) {
                status = "Off Duty";
            } else if (insideBreak(start, slotEnd, doctor)) {
                status = "Break";
            } else if (isSlotBooked(doctorId, date, start)) {
                status = "Booked";
            } else {
                status = "Available";
            }
            slots.add(new TimeSlot(start, slotEnd, status));
            start = slotEnd;
        }
        return slots;
    }

    public List<TimeSlot> generateDoctorSchedule(String doctorId, LocalDate date) {
        return generateSlotsForDoctor(doctorId, date);
    }

    public String getDoctorTodayStatus(String doctorId, LocalDate date, LocalTime currentTime) {
        Optional<Doctor> found = doctorService.searchById(doctorId);
        if (found.isEmpty()) {
            return "Off Duty";
        }
        Doctor doctor = found.get();
        if ("Inactive".equalsIgnoreCase(doctor.getStatus())) {
            return "Off Duty";
        }
        if ("On Leave".equalsIgnoreCase(doctor.getStatus())) {
            return "On Leave";
        }
        if (!worksOn(doctor, date.getDayOfWeek())) {
            return "Off Duty";
        }
        if (currentTime.isBefore(doctor.getStartTime()) || !currentTime.isBefore(doctor.getEndTime())) {
            return "Off Duty";
        }
        if (!currentTime.isBefore(doctor.getBreakStart()) && currentTime.isBefore(doctor.getBreakEnd())) {
            return "Break";
        }
        LocalTime slotStart = normalizeToSlotStart(doctor, currentTime);
        if (slotStart != null && isSlotBooked(doctorId, date, slotStart)) {
            return "Busy";
        }
        return "Available";
    }

    public boolean isSlotBooked(String doctorId, LocalDate date, LocalTime time) {
        return appointmentService.getAllAppointments().stream()
                .anyMatch(appointment -> sameDoctor(appointment, doctorId)
                        && appointment.getDate().equals(date)
                        && appointment.getTime().equals(time));
    }

    public boolean isDoctorAvailable(String doctorId, LocalDate date, LocalTime time) {
        return generateSlotsForDoctor(doctorId, date).stream()
                .anyMatch(slot -> slot.getStart().equals(time) && "Available".equals(slot.getStatus()));
    }

    public boolean bookAppointment(Appointment appointment) {
        if (!isDoctorAvailable(appointment.getDoctorId(), appointment.getDate(), appointment.getTime())) {
            return false;
        }
        appointmentService.addAppointment(appointment);
        return true;
    }

    public boolean hasAppointmentsForDoctor(String doctorId) {
        return appointmentService.hasAppointmentsForDoctor(doctorId);
    }

    public int deleteAppointmentsForDoctor(String doctorId) {
        return appointmentService.deleteAppointmentsForDoctor(doctorId);
    }

    public LocalDateTime getNextAvailableSlot(String doctorId) {
        LocalDate date = LocalDate.now();
        for (int day = 0; day < 60; day++) {
            LocalDate candidate = date.plusDays(day);
            for (TimeSlot slot : generateSlotsForDoctor(doctorId, candidate)) {
                if ("Available".equals(slot.getStatus()) && (day > 0 || slot.getStart().isAfter(LocalTime.now()))) {
                    return LocalDateTime.of(candidate, slot.getStart());
                }
            }
        }
        return null;
    }

    private boolean sameDoctor(Appointment appointment, String doctorId) {
        return appointment.getDoctorId() != null && !appointment.getDoctorId().isBlank()
                ? appointment.getDoctorId().equalsIgnoreCase(doctorId)
                : doctorService.searchById(doctorId).map(d -> d.getName().equalsIgnoreCase(appointment.getDoctorName())).orElse(false);
    }

    private boolean worksOn(Doctor doctor, DayOfWeek day) {
        return doctor.getWorkingDays().toUpperCase().contains(day.name());
    }

    private boolean insideBreak(LocalTime start, LocalTime end, Doctor doctor) {
        return start.isBefore(doctor.getBreakEnd()) && end.isAfter(doctor.getBreakStart());
    }

    private LocalTime normalizeToSlotStart(Doctor doctor, LocalTime currentTime) {
        if (currentTime.isBefore(doctor.getStartTime()) || !currentTime.isBefore(doctor.getEndTime())) {
            return null;
        }
        long minutes = java.time.Duration.between(doctor.getStartTime(), currentTime).toMinutes();
        long slotOffset = (minutes / doctor.getSlotDuration()) * doctor.getSlotDuration();
        return doctor.getStartTime().plusMinutes(slotOffset);
    }
}
